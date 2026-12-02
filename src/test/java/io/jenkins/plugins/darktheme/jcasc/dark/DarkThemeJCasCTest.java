package io.jenkins.plugins.darktheme.jcasc.dark;

import static io.jenkins.plugins.casc.misc.Util.toStringFromYamlFile;
import static io.jenkins.plugins.casc.misc.Util.toYamlString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;

import io.jenkins.plugins.casc.ConfigurationContext;
import io.jenkins.plugins.casc.ConfiguratorRegistry;
import io.jenkins.plugins.casc.misc.ConfiguredWithCode;
import io.jenkins.plugins.casc.misc.JenkinsConfiguredWithCodeRule;
import io.jenkins.plugins.casc.misc.junit.jupiter.WithJenkinsConfiguredWithCode;
import io.jenkins.plugins.darktheme.DarkThemeManagerFactory;
import io.jenkins.plugins.darktheme.jcasc.AbstractThemeJCasCTest;
import io.jenkins.plugins.thememanager.ThemeManagerFactory;
import io.jenkins.plugins.thememanager.ThemeManagerPageDecorator;
import io.jenkins.plugins.thememanager.ThemeSelection;
import org.junit.jupiter.api.Test;

@WithJenkinsConfiguredWithCode
class DarkThemeJCasCTest extends AbstractThemeJCasCTest {

    @Override
    protected Class<? extends ThemeManagerFactory> getThemeManagerFactory() {
        return DarkThemeManagerFactory.class;
    }

    @Test
    @ConfiguredWithCode("ConfigurationAsCodeSystem.yml")
    void testConfigSystem(JenkinsConfiguredWithCodeRule j) {
        ThemeSelection theme = ThemeManagerPageDecorator.get().getTheme();
        assertThat(theme.getLight(), instanceOf(DarkThemeManagerFactory.class));
        assertThat(theme.getDark(), instanceOf(DarkThemeManagerFactory.class));
    }

    @Test
    @ConfiguredWithCode("ConfigurationAsCodeSystem.yml")
    void testExportSystem(JenkinsConfiguredWithCodeRule j) throws Exception {
        ConfigurationContext context = new ConfigurationContext(ConfiguratorRegistry.get());
        String exported = toYamlString(getAppearanceRoot(context).get("themeManager"));
        assertThat(exported, is(toStringFromYamlFile(this, "ConfigurationAsCodeExport.yml")));
    }
}
