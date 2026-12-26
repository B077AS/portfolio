package [[package]];

import [[package]].config.Modules;
import io.github.b077as.summer.core.App;
import io.github.b077as.summer.core.Summer;
import io.github.b077as.summer.core.Use;

@App
@Use(Modules.class)
public class [[Name]] {

    void main(String[] args) {
        Summer.run(args);
    }
}
