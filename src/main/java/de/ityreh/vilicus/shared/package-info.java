/**
 * Cross-module building blocks. Open by design: every module may depend on it,
 * it depends on no module.
 */
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package de.ityreh.vilicus.shared;

import org.springframework.modulith.ApplicationModule;
