package mws.greeter.server;

import io.grpc.Context;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import mws.greeter.v1.*;

import java.util.Map;

public class GreeterImpl extends GreeterGrpc.GreeterImplBase {

    private static final Map<String, String> GREETINGS = Map.of(
            "en", "Hello, %s!",
            "de", "Hallo, %s!",
            "es", "¡Hola %s!",
            "hu", "Helló, %s!",
            "it", "Ciao, %s!",
            "sk", "Ahoj, %s!"
    );

    @Override
    public void sayHello(HelloRequest request,
                         StreamObserver<HelloResponse> responseObserver) {
        var name = request.getName();
        var response = HelloResponse.newBuilder()
                .setMessage(String.format(GREETINGS.get("en"), name))
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void sayHelloInLanguage(LocalizedHelloRequest request,
                                   StreamObserver<LocalizedHelloResponse> responseObserver) {
        var greeting = GREETINGS.get(request.getLanguageCode());
        if (greeting == null) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Unsupported language: %s".formatted(request.getLanguageCode()))
                    .asRuntimeException());
            return;
        }
        var response = LocalizedHelloResponse.newBuilder()
                .setMessage(greeting.formatted(request.getName()))
                .setLanguageCode(request.getLanguageCode())
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getSupportedLanguages(GetSupportedLanguagesRequest request, StreamObserver<GetSupportedLanguagesResponse> responseObserver) {
        var response = GetSupportedLanguagesResponse.newBuilder()
                .addAllLanguageCodes(GREETINGS.keySet())
                .build();
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void sayHelloInAllLanguages(HelloRequest request, StreamObserver<LocalizedHelloResponse> responseObserver) {
        for (var entry : GREETINGS.entrySet()) {
            if (Context.current().isCancelled()) {  // client gone or deadline exceeded
                return;
            }
            var languageCode = entry.getKey();
            var greeting = entry.getValue();
            var response = LocalizedHelloResponse.newBuilder()
                    .setMessage(greeting.formatted(request.getName()))
                    .setLanguageCode(languageCode)
                    .build();
            responseObserver.onNext(response);
            try {
                Thread.sleep(1000);  // simulates slow processing
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        responseObserver.onCompleted();
    }

}
