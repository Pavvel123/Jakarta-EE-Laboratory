package pl.core.security;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.security.enterprise.SecurityContext;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotAuthorizedException;

import java.lang.reflect.Method;

@SecuredRoles
@Interceptor
@Priority(Interceptor.Priority.APPLICATION)
public class RolesAuthorizationInterceptor {

    @Inject
    private SecurityContext securityContext;

    @AroundInvoke
    public Object checkRoles(InvocationContext ctx) throws Exception {
        if (securityContext.getCallerPrincipal() == null) {
            throw new NotAuthorizedException("Bearer"); // 401 Unauthorized
        }

        SecuredRoles annotation = findAnnotation(ctx.getMethod(), ctx.getTarget().getClass());
        if (annotation != null && annotation.value().length > 0) {
            boolean allowed = false;
            for (String role : annotation.value()) {
                if (securityContext.isCallerInRole(role)) {
                    allowed = true;
                    break;
                }
            }
            if (!allowed) {
                throw new ForbiddenException("Brak wymaganych uprawnień"); // 403 Forbidden
            }
        }
        return ctx.proceed();
    }

    private SecuredRoles findAnnotation(Method method, Class<?> targetClass) {
        if (method.isAnnotationPresent(SecuredRoles.class)) {
            return method.getAnnotation(SecuredRoles.class);
        }
        Class<?> realClass = targetClass.getSuperclass() != null && targetClass.getName().contains("$")
                ? targetClass.getSuperclass()
                : targetClass;
        return realClass.getAnnotation(SecuredRoles.class);
    }
}