package org.dpp.backend.ai;

import java.util.List;
import java.util.Map;

//{
//        "model": "gpt-6-astra",
//        "messages": [
//        {
//        "role": "developer",
//        "content": "You are a helpful assistant."
//        },
//        {
//        "role": "user",
//        "content": "Hello!"
//        }
//        ]
//        }
public record OpenAiRequest(String model,
                            List<OpenAiMessages> messages,
                            Map<String, String> response_format
) {
}
