package io.openems.edge.ess.iec104;

import org.osgi.service.cm.ConfigurationAdmin;
import org.osgi.service.component.ComponentContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.ConfigurationPolicy;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicy;
import org.osgi.service.component.annotations.ReferencePolicyOption;
import org.osgi.service.event.Event;
import org.osgi.service.event.EventConstants;
import org.osgi.service.event.EventHandler;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.openems.common.exceptions.OpenemsException;
import io.openems.edge.bridge.iec104.api.AbstractOpenemsIec104Component;
import io.openems.edge.bridge.iec104.api.Iec104Bridge;
import io.openems.edge.bridge.iec104.api.Iec104Component;
import io.openems.edge.bridge.iec104.api.Iec104Protocol;
import io.openems.edge.bridge.iec104.api.element.Iec104FloatElement;
import io.openems.edge.bridge.iec104.api.element.Iec104ScaledValueElement;
import io.openems.edge.bridge.iec104.api.element.Iec104SinglePointElement;
import io.openems.edge.common.component.OpenemsComponent;
import io.openems.edge.common.event.EdgeEventConstants;
import io.openems.edge.ess.api.SymmetricEss;

/**
 * Implementation of an Energy Storage System (ESS) connected via IEC
 * 60870-5-104.
 * 
 * <p>
 * This component maps configurable IOA addresses to standard OpenEMS ESS
 * channels (SOC, Active Power, etc.) and BESS-specific channels (Battery
 * Voltage, Current, Temperature, etc.).
 */
@Designate(ocd = Iec104EssConfig.class, factory = true)
@Component(//
		name = "Ess.Iec104", //
		immediate = true, //
		configurationPolicy = ConfigurationPolicy.REQUIRE, //
		property = { //
				EventConstants.EVENT_TOPIC + "=" + EdgeEventConstants.TOPIC_CYCLE_AFTER_PROCESS_IMAGE //
		})
public class Iec104EssImpl extends AbstractOpenemsIec104Component
		implements Iec104Ess, SymmetricEss, Iec104Component, OpenemsComponent, EventHandler {

	private final Logger log = LoggerFactory.getLogger(Iec104EssImpl.class);

	private Iec104EssConfig config;

	@Reference
	private ConfigurationAdmin cm;

	@Reference(policy = ReferencePolicy.STATIC, policyOption = ReferencePolicyOption.GREEDY, cardinality = ReferenceCardinality.MANDATORY)
	private Iec104Bridge iec104Bridge;

	public Iec104EssImpl() {
		super(//
				OpenemsComponent.ChannelId.values(), //
				Iec104Component.ChannelId.values(), //
				SymmetricEss.ChannelId.values(), //
				Iec104Ess.ChannelId.values() //
		);
	}

	@Activate
	void activate(ComponentContext context, Iec104EssConfig config) throws OpenemsException {
		this.config = config;
		if (super.activate(context, config.id(), config.alias(), config.enabled(), this.cm, "iec104Bridge",
				config.iec104_id())) {
			return;
		}

		// Set static values
		this._setCapacity(config.capacity());
		this.channel(SymmetricEss.ChannelId.GRID_MODE).setNextValue(io.openems.edge.common.sum.GridMode.ON_GRID);
	}

	@Override
	@Deactivate
	protected void deactivate() {
		super.deactivate();
	}

	@Override
	protected void setIec104Bridge(Iec104Bridge bridge) {
		super.setIec104Bridge(bridge);
	}

	@Override
	protected void unsetIec104Bridge(Iec104Bridge bridge) {
		super.unsetIec104Bridge(bridge);
	}

	@Override
	protected Iec104Protocol defineIec104Protocol() {
		return new Iec104Protocol(//
				// Standard SymmetricEss channels
				m(SymmetricEss.ChannelId.SOC, //
						new Iec104ScaledValueElement(1)), //
				m(SymmetricEss.ChannelId.ACTIVE_POWER, //
						new Iec104FloatElement(2)), //
				m(SymmetricEss.ChannelId.REACTIVE_POWER, //
						new Iec104FloatElement(3)), //
				m(SymmetricEss.ChannelId.MIN_CELL_VOLTAGE, //
						new Iec104ScaledValueElement(8)), //
				m(SymmetricEss.ChannelId.MAX_CELL_VOLTAGE, //
						new Iec104ScaledValueElement(9)), //
				m(SymmetricEss.ChannelId.MIN_CELL_TEMPERATURE, //
						new Iec104ScaledValueElement(10)), //
				m(SymmetricEss.ChannelId.MAX_CELL_TEMPERATURE, //
						new Iec104ScaledValueElement(11)), //

				// BESS-specific channels
				m(Iec104Ess.ChannelId.BATTERY_VOLTAGE, //
						new Iec104FloatElement(4)), //
				m(Iec104Ess.ChannelId.BATTERY_CURRENT, //
						new Iec104FloatElement(5)), //
				m(Iec104Ess.ChannelId.BATTERY_POWER, //
						new Iec104FloatElement(6)), //
				m(Iec104Ess.ChannelId.BATTERY_TEMPERATURE, //
						new Iec104ScaledValueElement(7)), //
				m(Iec104Ess.ChannelId.SYSTEM_RUNNING, //
						new Iec104SinglePointElement(12)) //
		);
	}

	@Override
	public void handleEvent(Event event) {
		if (!this.isEnabled()) {
			return;
		}
		switch (event.getTopic()) {
		case EdgeEventConstants.TOPIC_CYCLE_AFTER_PROCESS_IMAGE:
			// Can add post-processing logic here if needed
			break;
		}
	}

	@Override
	public String debugLog() {
		return "SoC:" + this.getSoc().asString() //
				+ "|P:" + this.getActivePower().asString() //
				+ "|Running:" + this.channel(Iec104Ess.ChannelId.SYSTEM_RUNNING).value().asString();
	}

	@Override
	public int getCommonAddress() {
		return this.config.commonAddress();
	}

}
