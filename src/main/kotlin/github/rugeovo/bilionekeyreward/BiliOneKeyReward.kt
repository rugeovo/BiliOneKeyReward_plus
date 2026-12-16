package github.rugeovo.bilionekeyreward

import github.rugeovo.bilionekeyreward.auth.Sessions
import github.rugeovo.bilionekeyreward.auth.LoginRequests
import github.rugeovo.bilionekeyreward.config.Settings
import github.rugeovo.bilionekeyreward.integration.intermenu.InterMenuIntegration
import github.rugeovo.bilionekeyreward.storage.RewardRepository
import taboolib.common.platform.Plugin

object BiliOneKeyReward : Plugin() {
    override fun onActive() {
        Settings.initialize()
        RewardRepository.open()
        LoginRequests.initialize()
        InterMenuIntegration.initialize()
    }

    override fun onDisable() {
        InterMenuIntegration.shutdown()
        Sessions.clear()
        RewardRepository.close()
    }
}


