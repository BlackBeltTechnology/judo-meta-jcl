package hu.blackbelt.judo.meta.jcl.osgi;

/*-
 * #%L
 * Judo :: Jcl :: Model :: OSGi
 * %%
 * Copyright (C) 2018 - 2022 BlackBelt Technology
 * %%
 * This program and the accompanying materials are made available under the
 * terms of the Eclipse Public License 2.0 which is available at
 * http://www.eclipse.org/legal/epl-2.0.
 * 
 * This Source Code may also be made available under the following Secondary
 * Licenses when the conditions for such availability set forth in the Eclipse
 * Public License, v. 2.0 are satisfied: GNU General Public License, version 2
 * with the GNU Classpath Exception which is
 * available at https://www.gnu.org/software/classpath/license.html.
 * 
 * SPDX-License-Identifier: EPL-2.0 OR GPL-2.0 WITH Classpath-exception-2.0
 * #L%
 */

import hu.blackbelt.judo.meta.jcl.jcldsl.runtime.JclDslModel;
import hu.blackbelt.osgi.utils.osgi.api.BundleCallback;
import hu.blackbelt.osgi.utils.osgi.api.BundleTrackerManager;
import hu.blackbelt.osgi.utils.osgi.api.BundleUtil;
import lombok.extern.slf4j.Slf4j;
import org.osgi.framework.Bundle;
import org.osgi.framework.BundleContext;
import org.osgi.framework.ServiceRegistration;
import org.osgi.framework.VersionRange;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.Designate;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static hu.blackbelt.judo.meta.jcl.jcldsl.runtime.JclDslModel.LoadArguments.jclDslLoadArgumentsBuilder;
import static hu.blackbelt.judo.meta.jcl.jcldsl.runtime.JclDslModel.loadJclDslModel;
import static java.util.Optional.ofNullable;

@Component(immediate = true)
@Slf4j
@Designate(ocd = JclDslModelBundleTracker.TrackerConfig.class)
public class JclDslModelBundleTracker {

    public static final String JCLDSL_MODELS = "JclDsl-Models";

    @ObjectClassDefinition(name="JclDsl Model Bundle TTracker")
    public @interface TrackerConfig {
        @AttributeDefinition(
                name = "Tags",
                description = "Which tags are on the loaded model when there is no one defined in bundle"
        )
        String tags() default "";
    }

    @Reference
    BundleTrackerManager bundleTrackerManager;

    Map<String, ServiceRegistration<JclDslModel>> jclModelRegistrations = new ConcurrentHashMap<>();

    Map<String, JclDslModel> jclModels = new HashMap<>();

    TrackerConfig config;

    @Activate
    public void activate(final ComponentContext componentContext, final TrackerConfig trackerConfig) {
        this.config = trackerConfig;
        bundleTrackerManager.registerBundleCallback(this.getClass().getName(),
                new JclDslRegisterCallback(componentContext.getBundleContext()),
                new JclDslUnregisterCallback(),
                new JclDslBundlePredicate());
    }

    @Deactivate
    public void deactivate(final ComponentContext componentContext) {
        bundleTrackerManager.unregisterBundleCallback(this.getClass().getName());
    }

    private static class JclDslBundlePredicate implements Predicate<Bundle> {
        @Override
        public boolean test(Bundle trackedBundle) {
            return BundleUtil.hasHeader(trackedBundle, JCLDSL_MODELS);
        }
    }

    private class JclDslRegisterCallback implements BundleCallback {

        BundleContext bundleContext;

        public JclDslRegisterCallback(BundleContext bundleContext) {
            this.bundleContext = bundleContext;
        }


        @Override
        public void accept(Bundle trackedBundle) {
            List<Map<String, String>> entries = BundleUtil.getHeaderEntries(trackedBundle, JCLDSL_MODELS);


            for (Map<String, String> params : entries) {
                String key = params.get(JclDslModel.NAME);
                if (jclModelRegistrations.containsKey(key)) {
                    log.error("JclDsl model already loaded: " + key);
                } else {
                    if (params.containsKey(JclDslModel.META_VERSION_RANGE)) {
                        VersionRange versionRange = new VersionRange(params.get(JclDslModel.META_VERSION_RANGE).replaceAll("\"", ""));
                        if (versionRange.includes(bundleContext.getBundle().getVersion())) {
                            // Unpack model
                            try {
                                JclDslModel jclModel = loadJclDslModel(jclDslLoadArgumentsBuilder()
                                        .inputStream(trackedBundle.getEntry(params.get("file")).openStream())
                                        .name(params.get(JclDslModel.NAME))
                                        .version(trackedBundle.getVersion().toString())
                                        .checksum(Optional.ofNullable(params.get(JclDslModel.CHECKSUM)).orElse("notset"))
                                        .tags(Stream.of(ofNullable(params.get(JclDslModel.TAGS)).orElse(config.tags()).split(",")).collect(Collectors.toSet()))
                                        .acceptedMetaVersionRange(Optional.of(versionRange.toString()).orElse("[0,99)")));

                                log.info("Registering JclDsl model: " + jclModel);

                                ServiceRegistration<JclDslModel> modelServiceRegistration = bundleContext.registerService(JclDslModel.class, jclModel, jclModel.toDictionary());
                                jclModels.put(key, jclModel);
                                jclModelRegistrations.put(key, modelServiceRegistration);

                            } catch (IOException | JclDslModel.JclDslValidationException e) {
                                log.error("Could not load Psm model: " + params.get(JclDslModel.NAME) + " from bundle: " + trackedBundle.getBundleId(), e);
                            }
                        }
                    }
                }
            }
        }

        @Override
        public Thread process(Bundle bundle) {
            return null;
        }
    }

    private class JclDslUnregisterCallback implements BundleCallback {

        @Override
        public void accept(Bundle trackedBundle) {
            List<Map<String, String>> entries = BundleUtil.getHeaderEntries(trackedBundle, JCLDSL_MODELS);
            for (Map<String, String> params : entries) {
                String key = params.get(JclDslModel.NAME);

                if (jclModels.containsKey(key)) {
                    ServiceRegistration<JclDslModel> modelServiceRegistration = jclModelRegistrations.get(key);

                    if (modelServiceRegistration != null) {
                        log.info("Unregistering JclDsl model: " + jclModels.get(key));
                        modelServiceRegistration.unregister();
                        jclModelRegistrations.remove(key);
                        jclModels.remove(key);
                    }
                } else {
                    log.error("JclDsl Model is not registered: " + key);
                }
            }
        }

        @Override
        public Thread process(Bundle bundle) {
            return null;
        }
    }

}
