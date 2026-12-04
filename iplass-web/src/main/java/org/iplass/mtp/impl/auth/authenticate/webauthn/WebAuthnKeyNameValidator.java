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
 * WebAuthn のキー名の検証を行います。
 * 
 * <p>キー名は「かなり緩く」許可する方針とし、制御文字（Tab・改行を含む）のみ拒否します。
 * 日本語・英数字・スペース・記号・書式文字は許可します。</p>
 */
public final class WebAuthnKeyNameValidator {

	/** キー名の最大文字数（コードポイント） */
	public static final int MAX_LENGTH = 50;

	private WebAuthnKeyNameValidator() {
	}

	/**
	 * キー名を検証し、前後の空白を除去した値を返します。
	 * 
	 * @param keyName 検証対象のキー名
	 * @return 正規化後のキー名（未指定・空の場合は null）
	 * @throws WebAuthnApplicationException 最大長超過、または制御文字を含む場合
	 */
	public static String validate(String keyName) {
		if (keyName == null) {
			return null;
		}

		// 制御文字（Tab・改行を含む）は trim 前に判定する。タブ・改行だけの入力が
		// 「未設定」に化けて黙って受理されるのを避ける。
		int index = 0;
		while (index < keyName.length()) {
			int cp = keyName.codePointAt(index);
			if (Character.getType(cp) == Character.CONTROL) {
				throw new WebAuthnApplicationException("keyName contains control characters.");
			}
			index += Character.charCount(cp);
		}

		String trimmed = keyName.strip();
		if (trimmed.isEmpty()) {
			return null;
		}

		int length = trimmed.codePointCount(0, trimmed.length());
		if (length > MAX_LENGTH) {
			throw new WebAuthnApplicationException("keyName must be " + MAX_LENGTH + " characters or less.");
		}

		return trimmed;
	}
}
