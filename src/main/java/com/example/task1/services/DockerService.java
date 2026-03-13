package com.example.task1.services;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.async.ResultCallback;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.ExecCreateCmdResponse;
import com.github.dockerjava.api.model.Frame;
import com.github.dockerjava.api.model.HostConfig;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class DockerService {

    private final DockerClient dockerClient;

    public DockerService(DockerClient dockerClient) {
        this.dockerClient = dockerClient;
    }

    public String startContainer(int cpuCount) {
        System.out.println(">>> startContainer called, cpuCount = " + cpuCount);

        HostConfig hostConfig = HostConfig.newHostConfig()
                .withNanoCPUs((long) cpuCount * 1_000_000_000L);
        System.out.println(">>> hostConfig created");

        CreateContainerResponse container = dockerClient
                .createContainerCmd("ubuntu")
                .withCmd("sleep", "infinity")
                .withHostConfig(hostConfig)
                .exec();
        System.out.println(">>> container created: " + container.getId());

        dockerClient.startContainerCmd(container.getId()).exec();
        System.out.println(">>> container started");

        return container.getId();
    }

    public String executeCommand(String containerId, String command) throws Exception {
        ExecCreateCmdResponse execCreate = dockerClient
                .execCreateCmd(containerId)
                .withAttachStdout(true)
                .withAttachStderr(true)
                .withCmd("sh", "-c", command)
                .exec();

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        dockerClient.execStartCmd(execCreate.getId())
                .exec(new ResultCallback.Adapter<Frame>() {
                    @Override
                    public void onNext(Frame frame) {
                        try {
                            outputStream.write(frame.getPayload());
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                })
                .awaitCompletion();

        return outputStream.toString();
    }

    public void stopContainer(String containerId) {
        try {
            dockerClient.stopContainerCmd(containerId).exec();
            dockerClient.removeContainerCmd(containerId).exec();
        } catch (Exception e) {
            System.err.println("Error stopping container: " + e.getMessage());
        }
    }

    public boolean isContainerRunning(String containerId) {
        var inspect = dockerClient.inspectContainerCmd(containerId).exec();
        return Boolean.TRUE.equals(inspect.getState().getRunning());
    }
}