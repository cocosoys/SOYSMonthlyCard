package soys.soysmonthlycard;

/**
 * 本插件对外契约常量：插件标识 / API 前缀 / ERP 模块标识 / 页面根。
 *
 * <p><b>唯一事实源</b>：Java 侧这四个值只允许从这里取，禁止再在 Expansion / Controller 里
 * 手抄字符串。前端（SPA 与静态玩家页）不读本类，改为消费托管层注入的
 * {@code __SOYS_CONTEXT__.js}（{@code apiFullPrefix} / {@code erpModuleId} / {@code erpModuleRoot}）。</p>
 *
 * <p><b>为什么 PAGE_ROOT 不调用 MCERP 的 NameSafe</b>：MCERP 对本插件是 {@code softdepend}，
 * 若在本类静态初始化里触达 {@code com.github.cocosoys.mc.mcerp.*}，未安装 MCERP 的服务器会在
 * 加载网页扩展时抛 {@code NoClassDefFoundError}。因此这里写字面量，派生一致性交给
 * {@code MonthlyCardContractTest} 在构建期断言（它可以直接调 {@code NameSafe.path}，
 * 因为 MCERP 只是编译期 systemPath 依赖）。</p>
 */
public final class MonthlyCardContract {

    /** owner 插件标识：= plugin.yml 的 name，也是页面前缀 / API 命名空间 / 语言源名的基础。 */
    public static final String PLUGIN_ID = "SOYSMonthlyCard";

    /**
     * API 命名空间缺省值：{@code /api + /plugins/<插件名>}。
     *
     * <p>仅作回退：运行期优先用网关实际的 {@code api-prefix} 现算（见
     * {@code MonthlyCardExpansion#resolveApiBase()}），改 api-prefix 后 CORS 声明不会失效。</p>
     */
    public static final String API_BASE = "/api/plugins/" + PLUGIN_ID;

    /**
     * ERP 模块 identifier：决定 MCERP 侧边栏模块路由 {@code /soysmonthlycarderp} 与菜单归属。
     *
     * <p>必须与前端 {@code web/src/soys/context.js} 的 1.4.x 回退常量（{@code soysmonthlycard-erp}）
     * 指向同一模块；1.5.0+ 由契约 {@code erpModuleId} 直接下发，回退常量只在旧托管层使用。</p>
     */
    public static final String MODULE_ID = "SOYSMonthlyCard-ERP";

    /**
     * 子应用页面根：owner 插件 web 前缀 + 模块路由根。
     *
     * <p>第二段 = MCERP {@code NameSafe.path(MODULE_ID)}（只保留字母数字下划线并转小写）。
     * 前端 {@code web/src/router/index.js} 的静态路由注册在该根下，主应用 WujieLink 取到
     * 子路径后推给子应用，两边必须逐字相同。</p>
     */
    public static final String PAGE_ROOT = "/web/plugins/" + PLUGIN_ID + "/soysmonthlycarderp";

    private MonthlyCardContract() {
    }
}
