package graph.service.route.assemble.edge;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import graph.enums.AgentTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;


@Slf4j
@Component
public class RouteEdge implements EdgeAction {
    @Override
    public String apply(OverAllState state) {
        String result = state.value(Constant.Question, "");
        return routeAgent.route(result);
    }
    
}
