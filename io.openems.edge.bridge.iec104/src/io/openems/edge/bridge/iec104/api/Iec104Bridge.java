package io.openems.edge.bridge.iec104.api;

import org.openmuc.j60870.Connection;

import io.openems.common.channel.Debounce;
import io.openems.common.channel.Level;
import io.openems.common.channel.PersistencePriority;
import io.openems.common.channel.Unit;
import io.openems.common.types.OpenemsType;
import io.openems.edge.common.channel.Doc;
import io.openems.edge.common.component.OpenemsComponent;

public interface Iec104Bridge extends OpenemsComponent {

	public enum ChannelId implements io.openems.edge.common.channel.ChannelId {
		SLAVE_COMMUNICATION_FAILED(Doc.of(Level.FAULT) //
				.debounce(10, Debounce.TRUE_VALUES_IN_A_ROW_TO_SET_TRUE)), //
		/**
		 * Number of ASDUs received since the last successful connection.
		 */
		ASDU_RECEIVED_COUNT(Doc.of(OpenemsType.LONG) //
				.unit(Unit.NONE) //
				.persistencePriority(PersistencePriority.HIGH) //
				.text("Number of ASDUs received")); //

		private final Doc doc;

		private ChannelId(Doc doc) {
			this.doc = doc;
		}

		@Override
		public Doc doc() {
			return this.doc;
		}
	}

	/**
	 * Gets the IEC 104 Connection.
	 * 
	 * @return the {@link Connection}
	 */
	public Connection getConnection();

	/**
	 * Gets the unique Common Addresses of ASDU from all active components.
	 * 
	 * @return a Set of common addresses
	 */
	public java.util.Set<Integer> getCommonAddresses();

	/**
	 * Adds a Iec104Component.
	 * 
	 * @param component the {@link Iec104Component}
	 */
	public void addComponent(Iec104Component component);

	/**
	 * Removes a Iec104Component.
	 * 
	 * @param component the {@link Iec104Component}
	 */
	public void removeComponent(Iec104Component component);

	/**
	 * Sends a Command ASDU to the connected IEC 104 slave.
	 * 
	 * @param command the Command {@link org.openmuc.j60870.ASdu}
	 * @throws io.openems.common.exceptions.OpenemsException on error
	 */
	public void sendCommand(org.openmuc.j60870.ASdu command) throws io.openems.common.exceptions.OpenemsException;

}
