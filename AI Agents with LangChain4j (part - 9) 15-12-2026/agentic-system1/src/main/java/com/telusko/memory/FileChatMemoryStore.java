package com.telusko.memory;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class FileChatMemoryStore implements ChatMemoryStore
{
    private final Path directory = Path.of("chat-memory");
    public FileChatMemoryStore()
    {
        try
        {
            Files.createDirectories(directory);
        } catch (IOException e)
        {
            throw new IllegalStateException("Failed to create chat memory directory", e);
        }
    }
    private Path getFile(Object memoryId) {
        String id = memoryId.toString();

        if (!id.matches("[a-zA-Z0-9_-]+")) {

            throw new IllegalArgumentException(
                    "Invalid memory ID"
            );
        }
        return directory.resolve(id + ".json");
    }

    @Override
    public List<ChatMessage> getMessages(Object memoryId)
    {

        Path file = getFile(memoryId);

        if (!Files.exists(file)) {
            return List.of();
        }
        try
        {
            String json=Files.readString(file);
            return ChatMessageDeserializer.messagesFromJson(json);

        }
        catch (IOException e)
        {
            throw new IllegalStateException("Failed to read chat memory file", e);
        }

    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages)
    {
        try
        {
            String json = ChatMessageSerializer
                    .messagesToJson(messages);

            Files.writeString(
                    getFile(memoryId),
                    json
            );
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Unable to save chat memory", e);
        }
    }

    @Override
    public void deleteMessages(Object memoryId)
    {
        try {

            Files.deleteIfExists(getFile(memoryId));

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Unable to delete chat memory", e
            );
        }
    }
}

