package com.stockmentor.util.prompt;

public abstract class PromptBuilder {

    public final String build(PromptContext context) {
        String role = defineRole();
        String data = formatData(context);
        String instruction = defineInstruction(context);
        return String.join("\n\n", role, data, instruction);
    }

    protected abstract String defineRole();

    protected abstract String formatData(PromptContext context);

    protected abstract String defineInstruction(PromptContext context);
}