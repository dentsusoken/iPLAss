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
 * WebAuthn のリクエスト内容が不正であることを表す例外です。
 * 
 * <p>キーの識別子が未指定、またはキー名が上限文字数を超えた場合に送出されます。</p>
 */
public class WebAuthnInvalidRequestException extends WebAuthnApplicationException {
	private static final long serialVersionUID = -2710439578798106321L;

	public WebAuthnInvalidRequestException() {
	}

	public WebAuthnInvalidRequestException(String message, Throwable cause) {
		super(message, cause);
	}

	public WebAuthnInvalidRequestException(String message) {
		super(message);
	}

	public WebAuthnInvalidRequestException(Throwable cause) {
		super(cause);
	}

}
