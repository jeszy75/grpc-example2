package mws.greeter.server;

import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import io.grpc.health.v1.HealthCheckResponse;
import io.grpc.protobuf.services.HealthStatusManager;
import io.grpc.protobuf.services.ProtoReflectionServiceV1;
import mws.greeter.GreeterDefaults;
import mws.greeter.v1.GreeterGrpc;

import java.io.IOException;

public class GreeterServer {

    static void main()
            throws IOException, InterruptedException {
        var healthStatusManager = new HealthStatusManager();

        Server server = Grpc.newServerBuilderForPort(GreeterDefaults.PORT, InsecureServerCredentials.create())
                .addService(new GreeterImpl())
                .addService(ProtoReflectionServiceV1.newInstance())
                .addService(healthStatusManager.getHealthService())
                .build()
                .start();

        healthStatusManager.setStatus(GreeterGrpc.SERVICE_NAME, HealthCheckResponse.ServingStatus.SERVING);

        System.out.printf("gRPC server started on port %d%n", GreeterDefaults.PORT);
        server.awaitTermination();
    }

}
