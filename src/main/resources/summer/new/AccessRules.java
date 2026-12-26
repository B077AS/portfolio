package [[package]].config;

import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.security.Rules;
import io.github.b077as.summer.security.SecurityRules;

/** Everything needs a login, except for what is open here. */
@Component
public class AccessRules implements SecurityRules {

    @Override
    public void rules(Rules rules) {
~if pages
        rules.open("/css/**");
~else
        // a browser cannot log in with a token. Set openapi.enabled=false on the server to have no description there
        rules.open("/docs", "/docs/**", "/openapi.json");
~end
    }
}
