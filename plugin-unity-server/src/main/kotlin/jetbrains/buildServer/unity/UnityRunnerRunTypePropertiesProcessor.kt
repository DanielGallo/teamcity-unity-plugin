package jetbrains.buildServer.unity

import jetbrains.buildServer.serverSide.InvalidProperty
import jetbrains.buildServer.serverSide.PropertiesProcessor
import jetbrains.buildServer.util.PropertiesUtil

class UnityRunnerRunTypePropertiesProcessor : PropertiesProcessor {
    override fun process(properties: MutableMap<String, String>?): MutableCollection<InvalidProperty> {
        val invalidProperties = ArrayList<InvalidProperty>()

        if (properties?.get(UnityConstants.PARAM_DETECTION_MODE).equals(UnityConstants.DETECTION_MODE_MANUAL)) {
            val unityRoot = properties?.get(UnityConstants.PARAM_UNITY_ROOT)
            if (PropertiesUtil.isEmptyOrNull(unityRoot)) {
                invalidProperties.add(InvalidProperty(UnityConstants.PARAM_UNITY_ROOT, "Unity version must be specified"))
            }
        }

        val buildProfile = properties?.get(UnityConstants.PARAM_BUILD_PROFILE)?.trim()
        if (!buildProfile.isNullOrEmpty()) {
            if (!buildProfile.endsWith(UnityConstants.ASSET_FILE_EXTENSION)) {
                invalidProperties.add(
                    InvalidProperty(
                        UnityConstants.PARAM_BUILD_PROFILE,
                        "Build Profile path should point to a .asset file (e.g. Assets/Settings/Build Profiles/MyProfile.asset)",
                    )
                )
            }

            val buildPlayerPath = properties?.get(UnityConstants.PARAM_BUILD_PLAYER_PATH)?.trim()
            val executeMethod = properties?.get(UnityConstants.PARAM_EXECUTE_METHOD)?.trim()
            val runEditorTests = properties?.get(UnityConstants.PARAM_RUN_EDITOR_TESTS)?.toBoolean() ?: false
            if (buildPlayerPath.isNullOrEmpty() && executeMethod.isNullOrEmpty() && !runEditorTests) {
                invalidProperties.add(
                    InvalidProperty(
                        UnityConstants.PARAM_BUILD_PLAYER_PATH,
                        "Player output path must be specified when a Build Profile is set. " +
                            "Otherwise Unity loads the project with the active profile and quits without performing a build. " +
                            "Alternatively, specify an Execute method to invoke a custom build script.",
                    )
                )
            }
        }

        return invalidProperties
    }
}
