package soys.soysmonthlycard;

import com.github.cocosoys.mc.mcerp.util.NameSafe;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 契约常量一致性断言：把「手写字面量」和 MCERP 的真实派生规则钉在一起。
 *
 * <p>MCERP 升级后若改了 {@link NameSafe#path(String)}（例如保留横线、改大小写策略），
 * 本测试会直接失败，而不是等线上菜单点进去 404 才发现。</p>
 */
class MonthlyCardContractTest {

    @Test
    void pageRootMustMatchMcErpNameSafeRule() {
        String expected = "/web/plugins/" + MonthlyCardContract.PLUGIN_ID
                + "/" + NameSafe.path(MonthlyCardContract.MODULE_ID);
        assertEquals(expected, MonthlyCardContract.PAGE_ROOT,
                "PAGE_ROOT 与 MCERP NameSafe.path(MODULE_ID) 派生结果不一致");
    }

    @Test
    void moduleRouteSegmentIsLowercaseSafeName() {
        String segment = MonthlyCardContract.PAGE_ROOT
                .substring(MonthlyCardContract.PAGE_ROOT.lastIndexOf('/') + 1);
        assertEquals("soysmonthlycarderp", segment);
        assertEquals(segment, NameSafe.path(MonthlyCardContract.MODULE_ID));
    }

    @Test
    void apiBaseFollowsOwnerPluginName() {
        assertEquals("/api/plugins/" + MonthlyCardContract.PLUGIN_ID, MonthlyCardContract.API_BASE);
        assertEquals(MonthlyCardContract.PLUGIN_ID, "SOYSMonthlyCard");
    }

    @Test
    void identifiersMustNotDriftApart() {
        // 页面根里的 owner 段必须就是插件标识，ERP 模块名必须以插件标识开头
        assertTrue(MonthlyCardContract.PAGE_ROOT.startsWith("/web/plugins/" + MonthlyCardContract.PLUGIN_ID + "/"));
        assertTrue(MonthlyCardContract.MODULE_ID.startsWith(MonthlyCardContract.PLUGIN_ID));
        assertFalse(MonthlyCardContract.PAGE_ROOT.contains("//"));
    }
}
