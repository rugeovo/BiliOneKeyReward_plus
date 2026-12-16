package github.rugeovo.bilionekeyreward.auth

// 避免自动生成包含 Cookie 的 toString，也用实例身份判断是否重新登录。
internal class Credentials(val cookie: String, val userId: String)
