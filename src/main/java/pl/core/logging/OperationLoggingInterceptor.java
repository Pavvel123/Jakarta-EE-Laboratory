package pl.core.logging;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.security.enterprise.SecurityContext;
import pl.vinyl.persistence.entity.VinylEntity;
import pl.vinyl.persistence.id.VinylId;

import java.util.logging.Level;
import java.util.logging.Logger;

@LogOperation
@Interceptor
@Priority(Interceptor.Priority.APPLICATION + 10)
public class OperationLoggingInterceptor {

    private static final Logger LOGGER = Logger.getLogger(OperationLoggingInterceptor.class.getName());

    @Inject
    private SecurityContext securityContext;

    @AroundInvoke
    public Object logOperation(InvocationContext ctx) throws Exception {
        Object result = ctx.proceed();

        String username = securityContext.getCallerPrincipal() != null
                ? securityContext.getCallerPrincipal().getName()
                : "ANONYMOUS";

        LogOperation annotation = ctx.getMethod().getAnnotation(LogOperation.class);
        String operation = (annotation != null && !annotation.value().isEmpty())
                ? annotation.value()
                : ctx.getMethod().getName();

        String resourceId = extractResourceId(ctx.getParameters());

        LOGGER.log(Level.INFO,
                "User [{0}] performed operation [{1}] on resource [{2}]",
                new Object[]{username, operation, resourceId});

        return result;
    }

    private String extractResourceId(Object[] params) {
        if (params == null) {
            return "UNKNOWN";
        }
        for (Object param : params) {
            if (param instanceof VinylEntity vinyl && vinyl.getId() != null) {
                return vinyl.getId().getId().toString();
            }
            if (param instanceof VinylId vinylId && vinylId.getId() != null) {
                return vinylId.getId().toString();
            }
        }
        return "UNKNOWN";
    }
}