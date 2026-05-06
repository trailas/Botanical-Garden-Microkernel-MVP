package contract;

import contract.dto.PluginExecutionResult;

public interface BotanicalPlugin {
    String getId();
    String getDisplayName();
    PluginCategory getCategory();
    String getDescription();
    String getActionLabel();

    default int getOrder() {
        return 0;
    }

    default boolean autoExecuteOnOpen() {
        return false;
    }

    PluginExecutionResult execute(BotanicalPluginContext context);
}
