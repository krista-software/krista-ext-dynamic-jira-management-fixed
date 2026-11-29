package app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.api;

import app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed.JiraAttributes;
import org.jvnet.hk2.annotations.ContractsProvided;
import org.jvnet.hk2.annotations.Service;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;
import java.util.Set;

/**
 * JAX-RS host for the OAuth Interactive (3LO) callback. Route: rest/{@value JiraAttributes#APPLICATION_PATH}/callback.
 */
@Service
@ApplicationPath(JiraAttributes.APPLICATION_PATH)
@ContractsProvided(Application.class)
public final class JiraApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(JiraOAuthCallbackResource.class);
    }
}
