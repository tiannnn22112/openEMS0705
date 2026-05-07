package io.openems.edge.ess.iec104;

import io.openems.common.channel.PersistencePriority;
import io.openems.common.channel.Unit;
import io.openems.common.types.OpenemsType;
import io.openems.edge.common.channel.Doc;
import io.openems.edge.ess.api.SymmetricEss;

/**
 * Interface for an IEC 104 ESS (Energy Storage System) Component.
 * 
 * <p>
 * This interface defines additional Channels specific to reading ESS data
 * via the IEC 60870-5-104 protocol.
 */
public interface Iec104Ess extends SymmetricEss {

	public enum ChannelId implements io.openems.edge.common.channel.ChannelId {
		/**
		 * Battery Voltage.
		 * <ul>
		 * <li>Type: Integer
		 * <li>Unit: V (deciVolts from IEC104, scaled to V)
		 * </ul>
		 */
		BATTERY_VOLTAGE(Doc.of(OpenemsType.INTEGER) //
				.unit(Unit.VOLT) //
				.persistencePriority(PersistencePriority.HIGH)), //
		/**
		 * Battery Current.
		 * <ul>
		 * <li>Type: Integer
		 * <li>Unit: A
		 * </ul>
		 */
		BATTERY_CURRENT(Doc.of(OpenemsType.INTEGER) //
				.unit(Unit.AMPERE) //
				.persistencePriority(PersistencePriority.HIGH)), //
		/**
		 * Battery Power.
		 * <ul>
		 * <li>Type: Integer
		 * <li>Unit: W
		 * </ul>
		 */
		BATTERY_POWER(Doc.of(OpenemsType.INTEGER) //
				.unit(Unit.WATT) //
				.persistencePriority(PersistencePriority.HIGH)), //
		/**
		 * Battery Temperature.
		 * <ul>
		 * <li>Type: Integer
		 * <li>Unit: °C
		 * </ul>
		 */
		BATTERY_TEMPERATURE(Doc.of(OpenemsType.INTEGER) //
				.unit(Unit.DEGREE_CELSIUS) //
				.persistencePriority(PersistencePriority.HIGH)), //
		/**
		 * System State / Running status.
		 * <ul>
		 * <li>Type: Boolean
		 * </ul>
		 */
		SYSTEM_RUNNING(Doc.of(OpenemsType.BOOLEAN) //
				.persistencePriority(PersistencePriority.HIGH) //
				.text("True if the ESS system is running")); //

		private final Doc doc;

		private ChannelId(Doc doc) {
			this.doc = doc;
		}

		@Override
		public Doc doc() {
			return this.doc;
		}
	}

}
