package github.rugeovo.bilionekeyreward.auth

/** 菜单关闭或刷新时令旧回调失效，不提前释放正在执行的 HTTP 请求。 */
internal class RequestGate {
    private var generation = 0

    fun refresh(): Int = ++generation
    fun current(token: Int) = token == generation
    fun invalidate() { generation++ }
}
