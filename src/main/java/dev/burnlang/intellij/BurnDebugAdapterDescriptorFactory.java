package dev.burnlang.intellij;

import com.intellij.execution.configurations.RunConfigurationOptions;
import com.intellij.execution.runners.ExecutionEnvironment;
import com.redhat.devtools.lsp4ij.dap.descriptors.DebugAdapterDescriptor;
import com.redhat.devtools.lsp4ij.dap.descriptors.DebugAdapterDescriptorFactory;
import org.jetbrains.annotations.NotNull;

/** Creates the Burn debug adapter, `burn debug --dap`, for a debug session. */
public final class BurnDebugAdapterDescriptorFactory extends DebugAdapterDescriptorFactory {
    @Override
    public DebugAdapterDescriptor createDebugAdapterDescriptor(@NotNull RunConfigurationOptions options,
                                                               @NotNull ExecutionEnvironment environment) {
        return new BurnDebugAdapterDescriptor(options, environment, getServerDefinition());
    }
}
