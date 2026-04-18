package com.as.agentscopeinit.tools;

import io.agentscope.core.message.ToolResultBlock;
import io.agentscope.core.tool.Tool;
import io.agentscope.core.tool.ToolParam;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BuiltinTools {

    @Tool(name = "get_current_time", description = "Get the current date and time")
    public ToolResultBlock getCurrentTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return ToolResultBlock.text("Current time: " + now.format(formatter));
    }

    @Tool(name = "get_random_value", description = "Get a random value between the boundary")
    public ToolResultBlock getRandomValue(@ToolParam(name = "min", description = "Minimum value") int min,
                                          @ToolParam(name = "max", description = "Maximum value") int max) {
        if (min > max){
            return ToolResultBlock.error("Min value must be less than or equal to max value");
        }
        int randomValue = (int) (Math.random() * (max - min + 1)) + min;
        return ToolResultBlock.text("Random value: " + randomValue);
    }
}
