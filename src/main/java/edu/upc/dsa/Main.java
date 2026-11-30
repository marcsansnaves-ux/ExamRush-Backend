package edu.upc.dsa;

import io.swagger.jaxrs.config.BeanConfig;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.grizzly.http.server.StaticHttpHandler;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;

import java.io.IOException;
import java.net.URI;

/**
 * Punto de entrada del servidor (misma estructura que la plantilla del profesor).
 *  - API REST:  http://localhost:8080/dsaApp/
 *  - Web:       http://localhost:8080/            (carpeta ./public)
 *  - Swagger:   http://localhost:8080/swagger/
 */
public class Main {
    public static final String BASE_URI = "http://localhost:8080/dsaApp/";

    public static HttpServer startServer() {
        // Busca los servicios REST en el paquete edu.upc.dsa.services
        final ResourceConfig rc = new ResourceConfig().packages("edu.upc.dsa.services");
        rc.register(MyExceptionMapper.class);

        rc.register(io.swagger.jaxrs.listing.ApiListingResource.class);
        rc.register(io.swagger.jaxrs.listing.SwaggerSerializers.class);

        BeanConfig beanConfig = new BeanConfig();
        beanConfig.setHost("localhost:8080");
        beanConfig.setBasePath("/dsaApp");
        beanConfig.setContact("Grupo Exam Rush - EETAC");
        beanConfig.setDescription("API REST de Exam Rush: usuarios, tienda, inventario, partidas y ranking");
        beanConfig.setResourcePackage("edu.upc.dsa.services");
        beanConfig.setTitle("Exam Rush API");
        beanConfig.setVersion("1.0.0");
        beanConfig.setScan(true);

        return GrizzlyHttpServerFactory.createHttpServer(URI.create(BASE_URI), rc);
    }

    public static void main(String[] args) throws IOException {
        final HttpServer server = startServer();

        StaticHttpHandler staticHttpHandler = new StaticHttpHandler("./public/");
        server.getServerConfiguration().addHttpHandler(staticHttpHandler, "/");

        System.out.println("Exam Rush en marcha:");
        System.out.println("  Web:     http://localhost:8080/");
        System.out.println("  API:     " + BASE_URI);
        System.out.println("  Swagger: http://localhost:8080/swagger/");
        System.out.println("Pulsa ENTER para parar el servidor...");
        System.in.read();
        server.shutdownNow();
    }
}
