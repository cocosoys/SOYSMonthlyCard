package soys.soysmonthlycard.expansion;

import com.github.cocosoys.mc.soyshttpovermc.annotations.ApiName;
import com.github.cocosoys.mc.soyshttpovermc.annotations.GetMapping;
import com.github.cocosoys.mc.soyshttpovermc.api.SoysExpansion;
import com.github.cocosoys.mc.soyshttpovermc.api.SoysHttpOverMcApi;
import com.github.cocosoys.mc.soyshttpovermc.util.AjaxResult;
import soys.soysmonthlycard.MonthlyCardContract;
import soys.soysmonthlycard.SOYSMonthlyCard;
import soys.soysmonthlycard.spring.controller.MonthlyCardController;

import java.util.Arrays;
import java.util.List;

/**
 * SOYSMonthlyCard 的 SOYSHTTPOverMC 扩展定义。
 *
 * <p>由主类在检测到 SOYSHTTPOverMC 已加载时创建并 {@link #register()}：
 * 框架自动完成业务端点注册、{@code dist/} 页面托管（用户侧 + 管理 ERP）、CORS 与卸载。</p>
 *
 * <p>端点统一挂 {@code /api/plugins/SOYSMonthlyCard} 前缀；
 * 页面托管于 {@code /web/plugins/SOYSMonthlyCard}（与 web 工程 publicPath 一致）。</p>
 */
public final class MonthlyCardExpansion extends SoysExpansion {

    private final SOYSMonthlyCard plugin;
    private final MonthlyCardController controller;

    public MonthlyCardExpansion(SOYSMonthlyCard plugin) {
        this.plugin = plugin;
        this.controller = new MonthlyCardController(plugin);
    }

    @Override
    public String getIdentifier() {
        return MonthlyCardContract.PLUGIN_ID;
    }

    @Override
    public String getAuthor() {
        return "SOYS";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }

    /** 前端资源根：自动托管 jar 内 dist/（磁盘 plugins/SOYSMonthlyCard/dist 优先，支持热替换）。 */
    @Override
    protected String resourceRoot() {
        return "dist";
    }

    /** 待注册端点：本扩展健康检查 + 业务控制器。 */
    @Override
    protected List<Object> buildControllers() {
        return Arrays.asList(this, controller);
    }

    /** 放开 CORS，便于网页在同源之外调用（管理面板/外部面板）。 */
    @Override
    protected CorsSpec[] cors() {
        return new CorsSpec[]{
                new CorsSpec(resolveApiBase(), "*",
                        "GET,POST,PUT,DELETE,OPTIONS", "*", false)
        };
    }

    /**
     * 运行期解析本插件的 API 命名空间。
     *
     * <p>CORS 的 pathPrefix 按<b>完整请求路径</b>前缀匹配（{@code CorsRegistry#match}），
     * 所以不能写死 {@code /api/plugins/...}：网关改了 {@code api-prefix} 后写死值会静默不命中。
     * 优先经 {@link #getApi()} 取网关卡实际前缀，取不到（旧版核心 / bootstrap 未就绪）
     * 才回退 {@link MonthlyCardContract#API_BASE}，与改动前行为一致。</p>
     */
    private String resolveApiBase() {
        try {
            SoysHttpOverMcApi api = getApi();
            if (api != null && api.getToolkit() != null) {
                String full = api.getToolkit().apiFullPrefix(plugin);
                if (full != null && !full.trim().isEmpty()) {
                    return full.trim();
                }
            }
        } catch (Throwable ignored) {
            // 旧版核心无该能力 / 平台未就绪：走契约缺省值
        }
        return MonthlyCardContract.API_BASE;
    }

    @ApiName("月卡插件健康检查")
    @GetMapping("/ping")
    public AjaxResult ping() {
        return AjaxResult.success("pong");
    }
}
