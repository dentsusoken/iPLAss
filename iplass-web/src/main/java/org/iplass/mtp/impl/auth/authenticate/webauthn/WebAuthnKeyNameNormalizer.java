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

import org.iplass.mtp.util.StringUtil;

/**
 * WebAuthn のキー名を正規化します。
 * 
 * <p>文字種別は制限せず、前後の空白を除いた後のコードポイント数のみを制限します。</p>
 */
public final class WebAuthnKeyNameNormalizer {

	/** キー名の最大文字数（コードポイント） */
	private static final int MAX_LENGTH = 50;

	private WebAuthnKeyNameNormalizer() {
	}

	/**
	 * キー名を正規化し、前後の空白を除去した値を返します。
	 * 
	 * @param keyName 正規化対象のキー名
	 * @return 正規化後のキー名（未指定・空の場合は null）
	 * @throws WebAuthnApplicationException 最大長を超えた場合
	 */
	public static String normalize(String keyName) {
		String normalized = StringUtil.stripToNull(keyName);
		if (normalized == null) {
			return null;
		}

		int length = normalized.codePointCount(0, normalized.length());
		if (length > MAX_LENGTH) {
			throw new WebAuthnApplicationException("keyName must be " + MAX_LENGTH + " characters or less.");
		}

		return normalized;
	}
}
