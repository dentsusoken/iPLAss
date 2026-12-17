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
 * WebAPI の {@code statusMap} により HTTP 400 を返す、WebAuthn のリクエスト不正を表す例外です。
 */
public class WebAuthnInvalidRequestException extends WebAuthnApplicationException {
	private static final long serialVersionUID = -2710439578798106321L;

	public WebAuthnInvalidRequestException(String message) {
		super(message);
	}

}
