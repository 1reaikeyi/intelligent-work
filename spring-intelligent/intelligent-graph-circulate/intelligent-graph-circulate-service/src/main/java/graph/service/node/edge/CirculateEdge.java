package graph.service.node.edge;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.EdgeAction;
import graph.constant.Constant;
import org.springframework.stereotype.Component;



@Component
public class CirculateEdge implements EdgeAction {

    @Override
    public String apply(OverAllState state) {
        String judge = state.value(Constant.judge, "");
        int retryCount = state.value(Constant.RetryCount, 0);
        if ("PASS".equals(judge)) {
            return Constant.RoutePass;
        }
        if (retryCount >= Constant.MaxRetry) {
            return Constant.RoutePass;
        }
        return Constant.RouteRetry;
    }
}
