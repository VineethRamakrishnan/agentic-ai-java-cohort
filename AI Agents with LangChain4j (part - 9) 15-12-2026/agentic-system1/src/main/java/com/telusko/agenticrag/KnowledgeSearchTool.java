package com.telusko.agenticrag;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingSearchResult;

public class KnowledgeSearchTool
{
    private final KnowledgeBase knowledgeBase;

    public KnowledgeSearchTool(
            KnowledgeBase knowledgeBase
    ) {

        this.knowledgeBase = knowledgeBase;
    }
    @Tool("""
            Search the educational knowledge base
            for course policies, refunds, certificates,
            course access and technical support information.

            Use this tool when organization-specific
            information is required.
            """)
    public String searchKnowledge(@P("A focused semantic search query") String query)
    {
        System.out.println("\n[RAG TOOL] Search query: " + query);
        // search query embedding --> user question embedding
        var queryEmbedding = knowledgeBase
                .getEmbeddingModel()
                .embed(query)
                .content();

        //semantic search request
        EmbeddingSearchRequest searchRequest =
                EmbeddingSearchRequest.builder()
                        .queryEmbedding(queryEmbedding)
                        .maxResults(3)
                        .minScore(0.5)
                        .build();
       var searchResult = knowledgeBase.getEmbeddingStore().search(searchRequest);

        if (searchResult.matches().isEmpty()) {

            return """
                    No relevant information was found
                    in the knowledge base.
                    """;
        }

        StringBuilder context = new StringBuilder();

        for (var match : searchResult.matches()) {

            TextSegment segment = match.embedded();

            context.append("Similarity score: ")

                    .append(match.score())

                    .append("\n")

                    .append(segment.text())

                    .append("\n\n");

            System.out.println("[RAG TOOL] Retrieved score: " + match.score());
        }
        return context.toString();
    }
}
