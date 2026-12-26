package io.jenkins.plugins.darktheme;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.sameInstance;

import hudson.ExtensionList;
import hudson.diagnosis.OldDataMonitor;
import io.jenkins.plugins.thememanager.ThemeManagerFactory;
import io.jenkins.plugins.thememanager.ThemeManagerFactoryDescriptor;
import io.jenkins.plugins.thememanager.ThemeManagerPageDecorator;
import io.jenkins.plugins.thememanager.ThemeSelection;
import io.jenkins.plugins.thememanager.ThemeUserProperty;
import java.nio.file.Files;
import jenkins.model.Jenkins;
import org.htmlunit.html.HtmlPage;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;
import org.jvnet.hudson.test.recipes.LocalData;

@WithJenkins
class DarkThemeSystemManagerFactoryTest {

    @Test
    @LocalData
    void migratesInstanceSetting(JenkinsRule j) throws Exception {
        ThemeManagerPageDecorator decorator = ThemeManagerPageDecorator.get();
        ThemeSelection theme = decorator.getTheme();
        assertThat(theme.getLight().getDescriptor().getThemeKey(), is("none"));
        assertThat(theme.getDark(), instanceOf(DarkThemeManagerFactory.class));
        assertThat(theme.getDark(), not(instanceOf(DarkThemeSystemManagerFactory.class)));
        assertThat(decorator.isDisableUserThemes(), is(true));

        String saved = Files.readString(j.jenkins
                .getRootDir()
                .toPath()
                .resolve("io.jenkins.plugins.thememanager.ThemeManagerPageDecorator.xml"));
        assertThat(saved, not(containsString("DarkThemeSystemManagerFactory")));
        assertThat(ExtensionList.lookupSingleton(OldDataMonitor.class).getData().isEmpty(), is(true));
    }

    @Test
    void preservesOtherSelections(JenkinsRule j) {
        ThemeManagerPageDecorator decorator = ThemeManagerPageDecorator.get();
        ThemeManagerFactory noOp = ThemeManagerFactoryDescriptor.all().stream()
                .filter(descriptor -> "none".equals(descriptor.getThemeKey()))
                .findFirst()
                .orElseThrow()
                .getInstance();
        decorator.setTheme(new ThemeSelection(new DarkThemeSystemManagerFactory(), noOp));
        DarkThemeSystemManagerFactory.migrate();
        assertThat(decorator.getTheme().getLight().getDescriptor().getThemeKey(), is("none"));
        assertThat(decorator.getTheme().getDark(), sameInstance(noOp));

        DarkThemeManagerFactory dark = new DarkThemeManagerFactory();
        decorator.setTheme(new ThemeSelection(dark, new DarkThemeSystemManagerFactory()));
        DarkThemeSystemManagerFactory.migrate();
        assertThat(decorator.getTheme().getLight(), sameInstance(dark));
        assertThat(decorator.getTheme().getDark(), instanceOf(DarkThemeManagerFactory.class));
        assertThat(decorator.getTheme().getDark(), not(instanceOf(DarkThemeSystemManagerFactory.class)));
    }

    @Test
    void userSettingStillLoads(JenkinsRule j) {
        ThemeUserProperty property =
                (ThemeUserProperty) Jenkins.XSTREAM2.fromXML("<io.jenkins.plugins.thememanager.ThemeUserProperty>"
                        + "<theme class=\"io.jenkins.plugins.darktheme.DarkThemeSystemManagerFactory\"/>"
                        + "</io.jenkins.plugins.thememanager.ThemeUserProperty>");
        ThemeSelection theme = property.getTheme();
        DarkThemeManagerFactory.DarkThemeManagerFactoryDescriptor dark =
                ExtensionList.lookupSingleton(DarkThemeManagerFactory.DarkThemeManagerFactoryDescriptor.class);
        assertThat(theme.getLight().getDescriptor(), sameInstance(dark));
        assertThat(theme.getDark().getDescriptor(), sameInstance(dark));
    }

    @Test
    void rendersAsDark(JenkinsRule j) throws Exception {
        ThemeManagerPageDecorator.get().setTheme(ThemeSelection.of(new DarkThemeSystemManagerFactory()));
        try (JenkinsRule.WebClient wc = j.createWebClient()) {
            wc.getOptions().setJavaScriptEnabled(false);
            HtmlPage page = wc.goTo("");
            String json = page.getElementById("theme-manager-theme").getTextContent();
            assertThat(json, containsString("\"light\":\"dark\""));
            assertThat(json, containsString("\"dark\":\"dark\""));
        }
    }

    @Test
    void savingAppearanceReplacesIt(JenkinsRule j) throws Exception {
        ThemeManagerPageDecorator.get().setTheme(ThemeSelection.of(new DarkThemeSystemManagerFactory()));
        try (JenkinsRule.WebClient wc = j.createWebClient()) {
            HtmlPage page = wc.goTo("manage/appearance/");
            j.submit(page.getFormByName("config"));
        }
        ThemeSelection theme = ThemeManagerPageDecorator.get().getTheme();
        assertThat(theme.getLight(), instanceOf(DarkThemeManagerFactory.class));
        assertThat(theme.getLight(), not(instanceOf(DarkThemeSystemManagerFactory.class)));
        assertThat(theme.getDark(), not(instanceOf(DarkThemeSystemManagerFactory.class)));
    }
}
