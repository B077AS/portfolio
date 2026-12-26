package [[package]].controller;

import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;

/** A first route. */
@Controller("/hello")
public class HelloController {

    @Get("/{name}")
    public String hello(String name) {
        return "Hello, " + name + "!";
    }
}
