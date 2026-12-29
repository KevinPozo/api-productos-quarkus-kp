package ec.edu.uce.gridcloud.dto;

public record InstanceInfo(
        String hostname,
        String ipPrivada,
        String zonaDisponibilidad
) {
}
