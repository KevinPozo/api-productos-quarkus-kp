package ec.edu.uce.gridcloud.resource;

import ec.edu.uce.gridcloud.dto.ApiResponse;
import ec.edu.uce.gridcloud.service.InstanceMetadataService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class HealthResource {

    @Inject
    DataSource dataSource;

    @Inject
    InstanceMetadataService metadataService;

    @GET
    public Response inicio() {
        ApiResponse<Map<String, Object>> body = new ApiResponse<>(
                metadataService.getInstanceInfo(),
                "API RESTful de Productos activa",
                Map.of(
                        "servicio", "productos-api-quarkus",
                        "entidad", "Producto",
                        "rutas", List.of(
                                "POST /productos",
                                "GET /productos",
                                "GET /productos/{id}",
                                "PUT /productos/{id}",
                                "DELETE /productos/{id}",
                                "GET /health"
                        )
                )
        );
        return Response.ok(body).build();
    }

    @GET
    @Path("/health")
    public Response health() {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                ApiResponse<Map<String, String>> body = new ApiResponse<>(
                        metadataService.getInstanceInfo(),
                        "Servicio saludable",
                        Map.of("estado", "UP", "baseDatos", "UP")
                );
                return Response.ok(body).build();
            }
        } catch (Exception e) {
            ApiResponse<Map<String, String>> body = new ApiResponse<>(
                    metadataService.getInstanceInfo(),
                    "Error de conexión con la base de datos",
                    Map.of("estado", "DOWN", "error", e.getMessage() != null ? e.getMessage() : "DB error")
            );
            return Response.status(Response.Status.SERVICE_UNAVAILABLE).entity(body).build();
        }

        return Response.status(Response.Status.SERVICE_UNAVAILABLE).build();
    }
}
