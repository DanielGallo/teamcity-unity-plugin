package jetbrains.buildServer.unity.fetchers

import jetbrains.buildServer.serverSide.InvalidProperty
import jetbrains.buildServer.unity.UnityConstants
import jetbrains.buildServer.unity.UnityRunnerRunTypePropertiesProcessor
import org.testng.Assert
import org.testng.annotations.DataProvider
import org.testng.annotations.Test

class UnityRunnerRunTypePropertiesProcessorTest {

    @DataProvider
    fun processData(): Array<Array<Any?>> {
        return arrayOf(
            arrayOf<Any?>(
                emptyMap<String, String>(),
                listOf<InvalidProperty>(),
            ),
            arrayOf<Any?>(
                mutableMapOf(UnityConstants.PARAM_UNITY_ROOT to "C:\\Program Files\\Unity\\2018.4.9f1"),
                listOf<InvalidProperty>(),
            ),
            arrayOf<Any?>(
                mutableMapOf(UnityConstants.PARAM_UNITY_ROOT to ""),
                listOf<InvalidProperty>(),
            ),
            arrayOf<Any?>(
                mutableMapOf(
                    UnityConstants.PARAM_DETECTION_MODE to UnityConstants.DETECTION_MODE_MANUAL,
                    UnityConstants.PARAM_UNITY_ROOT to "C:\\Program Files\\Unity\\2018.4.9f1",
                ),
                listOf<InvalidProperty>(),
            ),
            arrayOf<Any?>(
                mutableMapOf(
                    UnityConstants.PARAM_DETECTION_MODE to UnityConstants.DETECTION_MODE_MANUAL,
                    UnityConstants.PARAM_UNITY_ROOT to "",
                ),
                listOf(InvalidProperty(UnityConstants.PARAM_UNITY_ROOT, "")),
            ),
            arrayOf<Any?>(
                mutableMapOf(
                    UnityConstants.PARAM_DETECTION_MODE to UnityConstants.DETECTION_MODE_AUTO,
                    UnityConstants.PARAM_UNITY_ROOT to "C:\\Program Files\\Unity\\2018.4.9f1",
                ),
                listOf<InvalidProperty>(),
            ),
            arrayOf<Any?>(
                mutableMapOf(
                    UnityConstants.PARAM_DETECTION_MODE to UnityConstants.DETECTION_MODE_AUTO,
                    UnityConstants.PARAM_UNITY_ROOT to "",
                ),
                listOf<InvalidProperty>(),
            ),
        )
    }

    @Test(dataProvider = "processData")
    fun testProcess(parameters: MutableMap<String, String>, expectedInvalidProperties: List<InvalidProperty>) {
        val propertiesProcessorType = UnityRunnerRunTypePropertiesProcessor()

        val invalidProperties = propertiesProcessorType.process(parameters)

        Assert.assertEquals(invalidProperties.count(), expectedInvalidProperties.count())

        for ((actual, expected) in invalidProperties.zip(expectedInvalidProperties)) {
            Assert.assertEquals(actual.propertyName, expected.propertyName)
        }
    }

    @DataProvider
    fun buildProfileValidationData(): Array<Array<Any?>> {
        return arrayOf(
            arrayOf<Any?>("", false),
            arrayOf<Any?>("Assets/Settings/Build Profiles/Android.asset", false),
            arrayOf<Any?>("Assets/Settings/Build Profiles/Android", true),
            arrayOf<Any?>("Assets/Settings/Build Profiles/Android.txt", true),
        )
    }

    @Test(dataProvider = "buildProfileValidationData")
    fun `build profile path validation`(buildProfile: String, expectsInvalidProperty: Boolean) {
        val processor = UnityRunnerRunTypePropertiesProcessor()
        val params = mutableMapOf(UnityConstants.PARAM_BUILD_PROFILE to buildProfile)

        val invalidProperties = processor.process(params)

        val hasInvalidBuildProfile = invalidProperties.any { it.propertyName == UnityConstants.PARAM_BUILD_PROFILE }
        Assert.assertEquals(hasInvalidBuildProfile, expectsInvalidProperty)
    }

    @DataProvider
    fun buildProfileOutputValidationData(): Array<Array<Any?>> {
        val profile = "Assets/Settings/Build Profiles/Android.asset"
        return arrayOf(
            // no build profile: the player output path is not enforced
            arrayOf<Any?>(mutableMapOf<String, String>(), false),
            arrayOf<Any?>(mutableMapOf(UnityConstants.PARAM_BUILD_PROFILE to ""), false),
            // build profile without anything that makes Unity build
            arrayOf<Any?>(mutableMapOf(UnityConstants.PARAM_BUILD_PROFILE to profile), true),
            arrayOf<Any?>(
                mutableMapOf(
                    UnityConstants.PARAM_BUILD_PROFILE to profile,
                    UnityConstants.PARAM_BUILD_PLAYER_PATH to "   ",
                    UnityConstants.PARAM_EXECUTE_METHOD to "  ",
                ),
                true,
            ),
            // build profile with a player output path
            arrayOf<Any?>(
                mutableMapOf(
                    UnityConstants.PARAM_BUILD_PROFILE to profile,
                    UnityConstants.PARAM_BUILD_PLAYER_PATH to "build/player.apk",
                ),
                false,
            ),
            // build profile with a custom build script
            arrayOf<Any?>(
                mutableMapOf(
                    UnityConstants.PARAM_BUILD_PROFILE to profile,
                    UnityConstants.PARAM_EXECUTE_METHOD to "BuildScript.Build",
                ),
                false,
            ),
            // build profile used to run tests only
            arrayOf<Any?>(
                mutableMapOf(
                    UnityConstants.PARAM_BUILD_PROFILE to profile,
                    UnityConstants.PARAM_RUN_EDITOR_TESTS to "true",
                ),
                false,
            ),
        )
    }

    @Test(dataProvider = "buildProfileOutputValidationData")
    fun `player output path is required when a build profile is set`(
        params: MutableMap<String, String>,
        expectsInvalidProperty: Boolean,
    ) {
        val processor = UnityRunnerRunTypePropertiesProcessor()

        val invalidProperties = processor.process(params)

        val hasInvalidPlayerPath = invalidProperties.any { it.propertyName == UnityConstants.PARAM_BUILD_PLAYER_PATH }
        Assert.assertEquals(hasInvalidPlayerPath, expectsInvalidProperty)
    }
}
