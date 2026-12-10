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
package org.iplass.mtp.impl.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

import org.iplass.mtp.util.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * セキュリティヘッダーユーティリティ
 */
public class SecurityHeaderUtil {
	/** Content-Security-Policy ヘッダーデフォルト値 */
	public static final String DEFAULT_CONTENT_SECURITY_POLICY = "sandbox; default-src 'none'; style-src 'unsafe-inline'";
	/** X-Content-Type-Options ヘッダーデフォルト値 */
	public static final String DEFAULT_X_CONTENT_TYPE_OPTIONS = "nosniff";

	/** Content-Security-Policy ヘッダー名 */
	private static final String CONTENT_SECURITY_POLICY = "Content-Security-Policy";
	/** X-Content-Type-Options ヘッダー名 */
	private static final String X_CONTENT_TYPE_OPTIONS = "X-Content-Type-Options";

	/** ロガー */
	private static final Logger LOG = LoggerFactory.getLogger(SecurityHeaderUtil.class);

	/** CSPディレクティブの分割パターン */
	private static final Pattern CSP_DIRECTIVE_SPLIT_PATTERN = Pattern.compile("( |\\t)+");

	/**
	 * セキュリティヘッダー設定
	 * <p>
	 * セキュリティヘッダーに設定する値を管理する。
	 * </p>
	 */
	public static final class SecurityHeaderConfig {
		/** Content-Security-Policyヘッダーを利用するか */
		private boolean useContentSecurityPolicy;
		/** Content-Security-Policy */
		private String contentSecurityPolicy;

		/**
		 * Content-Security-Policy を利用するかを取得する
		 * @return Content-Security-Policy を利用する場合は true、利用しない場合は false
		 */
		public boolean isUseContentSecurityPolicy() {
			return useContentSecurityPolicy;
		}

		/**
		 * Content-Security-Policy を利用するかを設定する
		 * @param useContentSecurityPolicy Content-Security-Policy を利用する場合は true、利用しない場合は false
		 * @return 自インスタンス
		 */
		public SecurityHeaderConfig useContentSecurityPolicy(boolean useContentSecurityPolicy) {
			this.useContentSecurityPolicy = useContentSecurityPolicy;
			return this;
		}

		/**
		 * Content-Security-Policy を取得する
		 * @return Content-Security-Policy
		 */
		public String getContentSecurityPolicy() {
			return contentSecurityPolicy;
		}

		/**
		 * Content-Security-Policy を設定する
		 * @param contentSecurityPolicy Content-Security-Policy
		 * @return 自インスタンス
		 */
		public SecurityHeaderConfig contentSecurityPolicy(String contentSecurityPolicy) {
			this.contentSecurityPolicy = contentSecurityPolicy;
			return this;
		}
	}

	private SecurityHeaderUtil() {
	}

	/**
	 * Content-Security-Policy の値をチェックする
	 * <p>
	 * Service-Config の初期化時に設定された値を検査するために利用することを想定しています。<br>
	 * 検査対象の値が空・空白もしくは<code>sandbox</code>ディレクティブが含まれない場合に警告ログを出力します。
	 * </p>
	 * @param csp Content-Security-Policyの値
	 * @param clazz 設定を行っているServiceクラス
	 * @param propertyName Serviceで設定を行っているプロパティ名
	 */
	public static void checkContentSecurityPolicy(String csp, Class<?> clazz, String propertyName) {
		var cspDirectives = extractCspHeaderDirective(csp);

		if (!cspDirectives.stream()
				.anyMatch(s -> "sandbox".equals(s))) {
			LOG.warn(
					"The Content-Security-Policy setting for the `{}` property of the `{}` class is either not configured or does not contain the `sandbox` setting. (Configuration value: '{}')",
					propertyName, clazz.getSimpleName(), csp);
		}
	}

	/**
	 * セキュリティヘッダーを設定する
	 *
	 * <h3>設定するヘッダー値は以下の通り。</h3>
	 * <ul>
	 * <li>Content-Security-Policy： 設定が有効な場合のみ</li>
	 * <li>X-Content-Type-Options： 無条件設定</li>
	 * </ul>
	 *
	 * @param value セキュリティヘッダー値
	 * @param setHeaderMethod ヘッダー設定メソッド
	 * @param addHeaderMethod ヘッダー追加メソッド
	 */
	public static void setSecurityHeader(SecurityHeaderConfig value, BiConsumer<String, String> setHeaderMethod,
			BiConsumer<String, String> addHeaderMethod) {
		if (value.isUseContentSecurityPolicy()) {
			addHeaderMethod.accept(CONTENT_SECURITY_POLICY, value.getContentSecurityPolicy());
		}
		setHeaderMethod.accept(X_CONTENT_TYPE_OPTIONS, DEFAULT_X_CONTENT_TYPE_OPTIONS);
	}

	/**
	 * CSPヘッダー値からディレクティブ名を抽出する
	 * <p>
	 * CSPヘッダー値を分割し、ディレクティブ名を抽出してリストで返却します。<br>
	 * ディレクティブ名は小文字に変換されます。<br>
	 * </p>
	 * @param headerValue CSPヘッダー値
	 * @return ヘッダー値を分割して抽出したディレクティブ名のリスト
	 */
	private static List<String> extractCspHeaderDirective(String headerValue) {
		if (StringUtil.isBlank(headerValue)) {
			return Collections.emptyList();
		}

		var headerValues = headerValue.split(",");
		var directiveNames = new ArrayList<String>();

		for (var value : headerValues) {
			if (StringUtil.isBlank(value)) {
				continue;
			}

			Arrays.stream(value.split(";"))
					.map(String::trim)
					.filter(s -> StringUtil.isNotBlank(s))
					// ディレクティブ名を抽出
					.map(v -> CSP_DIRECTIVE_SPLIT_PATTERN.split(v)[0])
					.map(String::toLowerCase)
					.forEach(name -> {
						if (!directiveNames.contains(name)) {
							directiveNames.add(name);
						}
					});
		}

		return directiveNames;
	}
}
