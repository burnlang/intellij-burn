package dev.burnlang.intellij;

import com.intellij.execution.ExecutionException;
import com.intellij.execution.configurations.RunConfigurationOptions;
import com.intellij.execution.process.ProcessHandler;
import com.intellij.execution.runners.ExecutionEnvironment;
import com.intellij.openapi.fileTypes.FileType;
import com.intellij.openapi.fileTypes.FileTypeManager;
import com.redhat.devtools.lsp4ij.dap.client.LaunchUtils;
import com.redhat.devtools.lsp4ij.dap.configurations.options.FileOptionConfigurable;
import com.redhat.devtools.lsp4ij.dap.configurations.options.WorkingDirectoryConfigurable;
import com.redhat.devtools.lsp4ij.dap.definitions.DebugAdapterServerDefinition;
import com.redhat.devtools.lsp4ij.dap.descriptors.DebugAdapterDescriptor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * The Burn debug adapter: `burn debug --dap`, which speaks the Debug Adapter Protocol on stdin and stdout and runs
 * the program on bvm.
 */
public final class BurnDebugAdapterDescriptor extends DebugAdapterDescriptor {
    private static final String LAUNCH = """
            {
              "type": "burn",
              "name": "Debug Burn file",
              "request": "launch",
              "program": "${file}",
              "cwd": "${workspaceFolder}"
            }
            """;

    public BurnDebugAdapterDescriptor(@NotNull RunConfigurationOptions options,
                                      @NotNull ExecutionEnvironment environment,
                                      @Nullable DebugAdapterServerDefinition serverDefinition) {
        super(options, environment, serverDefinition);
    }

    private @Nullable String workingDirectory() {
        if (options instanceof WorkingDirectoryConfigurable configurable) {
            String dir = configurable.getWorkingDirectory();
            if (dir != null && !dir.isBlank()) {
                return dir;
            }
        }
        return environment.getProject().getBasePath();
    }

    @Override
    public ProcessHandler startServer() throws ExecutionException {
        return startServer(BurnToolchain.command(workingDirectory(), "debug", "--dap"));
    }

    @Override
    public @NotNull Map<String, Object> getDapParameters() {
        String file = options instanceof FileOptionConfigurable configurable ? configurable.getFile() : null;
        return LaunchUtils.getDapParameters(LAUNCH, new LaunchUtils.LaunchContext(file, workingDirectory()));
    }

    @Override
    public @Nullable FileType getFileType() {
        return FileTypeManager.getInstance().getFileTypeByExtension("bn");
    }
}
