package com.williamsolari;

import com.williamsolari.config.Modules;
import io.github.b077as.summer.core.App;
import io.github.b077as.summer.core.Summer;
import io.github.b077as.summer.core.Use;
import io.github.b077as.summer.web.Site;

/** The websites of William Solari in one application, told apart by the host name of the request. */
@App
@Use(Modules.class)
@Site("jolt")
@Site("summer")
public class WilliamSolariApplication {
    void main(String[] args) {
        Summer.run(args);
    }
}
