package Iot.Project.Anomalies.controller;


import Iot.Project.Anomalies.services.RunContext;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/run")
public class RunContextController {
    //THE BEAN
    private final RunContext context;


    public RunContextController(RunContext context) {
        this.context = context;
    }

    @PostMapping
    public RunContext set(
            @RequestParam String runId,
            @RequestParam(defaultValue = "false") boolean attack,
            @RequestParam(required = false) String type
    ){
        context.setRunId(runId);
        context.setAttack(attack);
        context.setAttackType(type);

        return context;
    }

    @GetMapping
    public RunContext current(){
        return context;
    }
}
