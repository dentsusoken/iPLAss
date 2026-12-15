/*
 * Copyright (C) 2026 DENTSU SOKEN INC. All Rights Reserved.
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
package org.iplass.mtp.impl.auth.authenticate.webauthn;

/**
 * WebAuthn の認証器（キー）が存在しないことを表す例外です。
 * 
 * <p>キーが存在しない場合と、他ユーザーのキーを指定された場合に送出されます。
 * キーの存在を推測させないため、他ユーザーのキーは存在しないものとして扱います。</p>
 */
public class WebAuthnNotFoundException extends WebAuthnApplicationException {
	private static final long serialVersionUID = 4810997235640917584L;

	public WebAuthnNotFoundException() {
	}

	public WebAuthnNotFoundException(String message, Throwable cause) {
		super(message, cause);
	}

	public WebAuthnNotFoundException(String message) {
		super(message);
	}

	public WebAuthnNotFoundException(Throwable cause) {
		super(cause);
	}

}
