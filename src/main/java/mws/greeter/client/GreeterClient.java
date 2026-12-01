package mws.greeter.client;

import io.grpc.*;
import mws.greeter.GreeterDefaults;
import mws.greeter.v1.*;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

public class GreeterClient {

    private final GreeterGrpc.GreeterBlockingStub stub;

    public GreeterClient(Channel channel) {
        this.stub = GreeterGrpc.newBlockingStub(channel);
    }

    private void callSayHello() {
        var request = HelloRequest.newBuilder()
                .setName("Sheldon")
                .build();
        HelloResponse response = stub.withDeadlineAfter(GreeterDefaults.DEADLINE_SECONDS, TimeUnit.SECONDS)
                .sayHello(request);
        System.out.printf("Response from server: %s%n", response.getMessage());
    }

    private void callSayHelloInLanguage() {
        var request = LocalizedHelloRequest.newBuilder()
                .setLanguageCode("sk")
                .setName("Sheldon")
                .build();
        LocalizedHelloResponse response = stub.withDeadlineAfter(GreeterDefaults.DEADLINE_SECONDS, TimeUnit.SECONDS)
                .sayHelloInLanguage(request);
        System.out.printf("Response from server: [%s] %s%n", response.getLanguageCode(), response.getMessage());
    }

    private void callGetSupportedLanguages() {
        var request = GetSupportedLanguagesRequest.getDefaultInstance();
        GetSupportedLanguagesResponse response = stub.withDeadlineAfter(GreeterDefaults.DEADLINE_SECONDS, TimeUnit.SECONDS)
                .getSupportedLanguages(request);
        System.out.printf("Response from server: %s%n", response.getLanguageCodesList());
    }

    private void callSayHelloInAllLanguages() {
        var request = HelloRequest.newBuilder()
                .setName("Sheldon")
                .build();
        Iterator<LocalizedHelloResponse> responses = stub.withDeadlineAfter(10, TimeUnit.SECONDS)
                .sayHelloInAllLanguages(request);
        System.out.println("==== Response from server ====");
        responses.forEachRemaining(response ->
                System.out.printf("[%s] %s%n", response.getLanguageCode(), response.getMessage()));
    }

    static void main() {
        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(GreeterDefaults.HOST, GreeterDefaults.PORT)
                .usePlaintext()
                .build();
        try {
            var client = new GreeterClient(channel);
            client.callSayHello();
            client.callSayHelloInLanguage();
            client.callGetSupportedLanguages();
            client.callSayHelloInAllLanguages();
        } catch (StatusRuntimeException e) {
            var status = e.getStatus();
            System.err.printf("RPC failed: %s (%s)%n",
                    status.getCode(), status.getDescription());
        } finally {
            channel.shutdown();
        }
    }

}
