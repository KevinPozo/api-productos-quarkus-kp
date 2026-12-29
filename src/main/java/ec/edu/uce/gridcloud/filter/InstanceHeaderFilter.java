package ec.edu.uce.gridcloud.filter;

import ec.edu.uce.gridcloud.dto.InstanceInfo;
import ec.edu.uce.gridcloud.service.InstanceMetadataService;
import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InstanceHeaderFilter implements ContainerResponseFilter {

    @Inject
    InstanceMetadataService metadataService;

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        InstanceInfo info = metadataService.getInstanceInfo();
        responseContext.getHeaders().putSingle("X-EC2-Hostname", info.hostname());
        responseContext.getHeaders().putSingle("X-EC2-Private-IP", info.ipPrivada());
        responseContext.getHeaders().putSingle("X-EC2-Availability-Zone", info.zonaDisponibilidad());
    }
}
