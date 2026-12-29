package ec.edu.uce.gridcloud.resource;

import ec.edu.uce.gridcloud.dto.ApiResponse;
import ec.edu.uce.gridcloud.entity.Producto;
import ec.edu.uce.gridcloud.service.InstanceMetadataService;
import io.quarkus.panache.common.Sort;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.List;
import java.util.Map;

@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoResource {

    @Inject
    InstanceMetadataService metadataService;

    @POST
    @Transactional
    public Response crear(@NotNull(message = "El cuerpo JSON es obligatorio") @Valid Producto nuevo) {
        nuevo.id = null;
        nuevo.persist();
        ApiResponse<Producto> body = new ApiResponse<>(
                metadataService.getInstanceInfo(),
                "Producto creado exitosamente",
                nuevo
        );
        return Response.created(URI.create("/productos/" + nuevo.id))
                .entity(body)
                .build();
    }

    @GET
    public Response listarTodos() {
        List<Producto> productos = Producto.listAll(Sort.by("id"));
        ApiResponse<List<Producto>> body = new ApiResponse<>(
                metadataService.getInstanceInfo(),
                "Listado de productos obtenido exitosamente (total: " + productos.size() + ")",
                productos
        );
        return Response.ok(body).build();
    }

    @GET
    @Path("/{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        Producto encontrado = Producto.findById(id);
        if (encontrado == null) {
            return noEncontrado(id);
        }
        ApiResponse<Producto> body = new ApiResponse<>(
                metadataService.getInstanceInfo(),
                "Producto obtenido exitosamente",
                encontrado
        );
        return Response.ok(body).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response actualizar(
            @PathParam("id") Long id,
            @NotNull(message = "El cuerpo JSON es obligatorio") @Valid Producto cambios
    ) {
        Producto existente = Producto.findById(id);
        if (existente == null) {
            return noEncontrado(id);
        }
        existente.nombre = cambios.nombre;
        existente.categoria = cambios.categoria;
        existente.precio = cambios.precio;
        existente.stock = cambios.stock;
        existente.descripcion = cambios.descripcion;

        ApiResponse<Producto> body = new ApiResponse<>(
                metadataService.getInstanceInfo(),
                "Producto actualizado exitosamente",
                existente
        );
        return Response.ok(body).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response eliminar(@PathParam("id") Long id) {
        Producto existente = Producto.findById(id);
        if (existente == null) {
            return noEncontrado(id);
        }
        existente.delete();
        ApiResponse<Map<String, Object>> body = new ApiResponse<>(
                metadataService.getInstanceInfo(),
                "Producto eliminado exitosamente",
                Map.of("idEliminado", id)
        );
        return Response.ok(body).build();
    }

    private Response noEncontrado(Long id) {
        ApiResponse<Map<String, Object>> body = new ApiResponse<>(
                metadataService.getInstanceInfo(),
                "Producto con ID " + id + " no encontrado",
                Map.of("idBuscado", id)
        );
        return Response.status(Response.Status.NOT_FOUND)
                .entity(body)
                .build();
    }
}
