package github.rugeovo.bilionekeyreward.integration

import org.bukkit.entity.Player
import taboolib.common.platform.function.adaptCommandSender
import taboolib.module.kether.KetherShell
import taboolib.module.kether.ScriptOptions

internal fun Player.runScript(script: String, vararg variables: Pair<String, Any>) {
    KetherShell.eval(script, options = ScriptOptions(
        sender = adaptCommandSender(this),
        context = { variables.forEach { (name, value) -> set(name, value) } }
    ))
}
