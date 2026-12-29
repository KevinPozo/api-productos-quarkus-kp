package ec.edu.uce.gridcloud.dto;

public record ApiResponse<T>(
        InstanceInfo instancia,
        String mensaje,
        T datos
) {
}
