package io.jenkins.plugins.darktheme;

import hudson.ExtensionList;
import hudson.init.InitMilestone;
import hudson.init.Initializer;
import io.jenkins.plugins.thememanager.ThemeManagerFactory;
import io.jenkins.plugins.thememanager.ThemeManagerFactoryDescriptor;
import io.jenkins.plugins.thememanager.ThemeManagerPageDecorator;
import io.jenkins.plugins.thememanager.ThemeSelection;
import java.util.logging.Logger;
import org.kohsuke.accmod.Restricted;
import org.kohsuke.accmod.restrictions.NoExternalUse;

/**
 * Dark (System) from earlier releases, kept so that settings saved with it still load.
 *
 * <p>Theme Manager now selects a separate light and dark theme, so this variant is no longer offered.
 * It renders as Dark. At startup the instance setting is converted to no-op for light mode and
 * Dark for dark mode.
 *
 * @deprecated select {@link DarkThemeManagerFactory} for dark mode
 */
@Deprecated
@Restricted(NoExternalUse.class)
public class DarkThemeSystemManagerFactory extends DarkThemeManagerFactory {

    private static final Logger LOGGER = Logger.getLogger(DarkThemeSystemManagerFactory.class.getName());

    @Override
    public ThemeManagerFactoryDescriptor getDescriptor() {
        return ExtensionList.lookupSingleton(DarkThemeManagerFactory.DarkThemeManagerFactoryDescriptor.class);
    }

    @Initializer(after = InitMilestone.SYSTEM_CONFIG_ADAPTED)
    public static void migrate() {
        ThemeManagerPageDecorator decorator = ThemeManagerPageDecorator.get();
        ThemeSelection selection = decorator.getTheme();
        ThemeManagerFactory light = selection.getLight();
        ThemeManagerFactory dark = selection.getDark();
        if (!(light instanceof DarkThemeSystemManagerFactory) && !(dark instanceof DarkThemeSystemManagerFactory)) {
            return;
        }
        decorator.setTheme(new ThemeSelection(
                light instanceof DarkThemeSystemManagerFactory
                        ? ThemeManagerFactoryDescriptor.all().stream()
                                .filter(descriptor -> "none".equals(descriptor.getThemeKey()))
                                .findFirst()
                                .orElseThrow()
                                .getInstance()
                        : light,
                dark instanceof DarkThemeSystemManagerFactory ? new DarkThemeManagerFactory() : dark));
        decorator.save();
        LOGGER.info("Replaced Dark (System) with no-op for light mode and Dark for dark mode");
    }
}
