package com.telusko.guardrails;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.guardrail.OutputGuardrail;
import dev.langchain4j.guardrail.OutputGuardrailResult;

public class CustomOutputGuardrail implements OutputGuardrail
{
    @Override
    public OutputGuardrailResult validate(AiMessage aiMessage)
    {

        System.out.println("\n[OUTPUT GUARDRAIL] Validating response...");


        // Extract the generated response.

        String output = aiMessage.text();


        // ==========================================
        // RULE 1: EMPTY RESPONSE
        // ==========================================

        if (output == null || output.isBlank()) {

            return fatal(
                    "AI returned an empty response."
            );
        }


        // ==========================================
        // RULE 2: WORD COUNT VALIDATION
        // ==========================================

        // trim() removes surrounding whitespace.
        //
        // split("\\s+") splits the response wherever
        // one or more whitespace characters occur.
        //
        // The array length gives a simple word count.

        int wordCount =

                output.trim().split("\\s+").length;


        System.out.println(
                "Generated word count: " + wordCount
        );


        if (wordCount > 50) {


            // ==========================================
            // REPROMPT THE LLM
            // ==========================================

            // WHAT:
            // Ask the model to generate an improved
            // response using additional instructions.
            //
            // WHY:
            // We do not immediately reject a useful
            // answer just because it is too long.
            //
            // Instead, give the LLM an opportunity
            // to correct its response.
            //
            // HOW:
            // reprompt() provides:
            //
            // 1. Validation failure reason.
            // 2. Additional corrective instruction.
            //
            // LangChain4j handles the subsequent
            // model request automatically.

            System.out.println(
                    "[OUTPUT GUARDRAIL] Reprompting model."
            );


            return reprompt(

                    "Response exceeds 50 words.",

                    """
                    Rewrite your previous answer.
                    Use a maximum of 50 words.
                    Preserve the important technical information.
                    """
            );
        }


        // ==========================================
        // OUTPUT VALIDATION PASSED
        // ==========================================

        System.out.println(
                "[OUTPUT GUARDRAIL] Response accepted."
        );


        return success();
    }
}
