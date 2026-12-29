package ec.edu.uce.gridcloud.filter;

import ec.edu.uce.gridcloud.dto.ApiResponse;
import ec.edu.uce.gridcloud.service.InstanceMetadataService;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.List;

@Provider
public class ValidationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    @Inject
    InstanceMetadataService metadataService;

    @Override
    public Response toResponse(ConstraintViolationException exception) {
        List<String> errores = exception.getConstraintViolations()
                .stream()
                .map(ConstraintViolation::getMessage)
                .toList();

        ApiResponse<List<String>> body = new ApiResponse<>(
                metadataService.getInstanceInfo(),
                "Datos de entrada inválidos",
                errores
        );

        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(body)
                .build();
    }
}
