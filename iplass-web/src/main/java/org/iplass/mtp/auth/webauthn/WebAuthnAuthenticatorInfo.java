/*
 * Copyright (C) 2024 DENTSU SOKEN INC. All Rights Reserved.
 * 
 * Unless you have purchased a commercial license,
 * the following license terms apply:
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 * 
 * You should have received a copy of the GNU Affero General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package org.iplass.mtp.auth.webauthn;

import java.sql.Timestamp;

import org.iplass.mtp.auth.token.AuthTokenInfo;

public interface WebAuthnAuthenticatorInfo extends AuthTokenInfo {

	public String getAuthenticatorDisplayName();

	public Timestamp getLastLoginDate();

	/**
	 * <% if (doclang == "ja") {%>
	 * ユーザーが設定したキー名を返します。
	 * キー名が未設定の場合は、認証器の表示名（AAGUID から自動決定された名前）を返します。
	 * <%} else {%>
	 * Returns the key name set by the user.
	 * If no key name is set, returns the authenticator display name determined from its AAGUID.
	 * <%}%>
	 *
	 * @return <%if (doclang == "ja") {%>キー名（未設定の場合は認証器の表示名）<%} else {%>the key name, or the authenticator display name if unset<%}%>
	 */
	public default String getKeyName() {
		return getAuthenticatorDisplayName();
	}

}
