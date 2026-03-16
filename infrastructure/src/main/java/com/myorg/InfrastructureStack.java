package com.myorg;

import software.amazon.awscdk.*;
import software.amazon.awscdk.services.ec2.*;
import software.constructs.Construct;

public class InfrastructureStack extends Stack {

    public InfrastructureStack(final Construct scope, final String id, final StackProps props) {
        super(scope, id, props);

        CfnKeyPair keyPair = CfnKeyPair.Builder.create(this, "ExecutorKeyPair")
                .keyName("executor-key")
                .build();

        // Koristi default VPC
        IVpc vpc = Vpc.fromLookup(this, "DefaultVpc", VpcLookupOptions.builder()
                .isDefault(true)
                .build());

        // Security Group
        SecurityGroup sg = SecurityGroup.Builder.create(this, "ExecutorSG")
                .vpc(vpc)
                .allowAllOutbound(true)
                .description("Security group for remote executor")
                .build();

        sg.addIngressRule(Peer.anyIpv4(), Port.tcp(22), "SSH");
        sg.addIngressRule(Peer.anyIpv4(), Port.tcp(2375), "Docker API");

        // User Data
        UserData userData = UserData.forLinux();
        userData.addCommands(
                "apt-get update -y",
                "apt-get install -y docker.io",
                "systemctl enable docker",
                "mkdir -p /etc/systemd/system/docker.service.d",
                "echo '[Service]' > /etc/systemd/system/docker.service.d/override.conf",
                "echo 'ExecStart=' >> /etc/systemd/system/docker.service.d/override.conf",
                "echo 'ExecStart=/usr/bin/dockerd -H fd:// -H tcp://0.0.0.0:2375' >> /etc/systemd/system/docker.service.d/override.conf",
                "systemctl daemon-reload",
                "systemctl restart docker",
                "docker pull ubuntu:latest"
        );

        // EC2 instanca
        Instance instance = Instance.Builder.create(this, "ExecutorInstance")
                .instanceType(InstanceType.of(InstanceClass.T3, InstanceSize.MICRO))
                .machineImage(MachineImage.genericLinux(java.util.Map.of(
                        "eu-north-1", "ami-073130f74f5ffb161"
                )))
                .keyName("executor-key")
                .vpc(vpc)
                .securityGroup(sg)
                .userData(userData)
                .build();

        // Output
        CfnOutput.Builder.create(this, "InstancePublicIp")
                .value(instance.getInstancePublicIp())
                .description("EC2 Public IP")
                .build();
    }
}