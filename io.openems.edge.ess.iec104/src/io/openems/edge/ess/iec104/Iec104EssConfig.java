package io.openems.edge.ess.iec104;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(//
		name = "ESS IEC 104", //
		description = "Implements an Energy Storage System connected via IEC 60870-5-104. "
				+ "Configure IOA (Information Object Address) for each data point.")
@interface Iec104EssConfig {

	@AttributeDefinition(name = "Component-ID", description = "Unique ID of this Component")
	String id() default "ess0";

	@AttributeDefinition(name = "Alias", description = "Human-readable name of this Component; defaults to Component-ID")
	String alias() default "";

	@AttributeDefinition(name = "Is enabled?", description = "Is this Component enabled?")
	boolean enabled() default true;

	@AttributeDefinition(name = "IEC104-Bridge-ID", description = "ID of the IEC 104 Bridge Component")
	String iec104_id() default "iec1040";

	@AttributeDefinition(name = "Common Address", description = "The Common Address of ASDU (Target Station Address)")
	int commonAddress() default 1;

	@AttributeDefinition(name = "Capacity", description = "Net Capacity of the ESS in [Wh]")
	int capacity() default 100000;

	String webconsole_configurationFactory_nameHint() default "ESS IEC 104 [{id}]";
}
