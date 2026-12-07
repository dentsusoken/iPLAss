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
import org.iplass.mtp.web.HttpHeaders;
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

	/** ロガー */
	private static final Logger LOG = LoggerFactory.getLogger(SecurityHeaderUtil.class);

	/** CSPディレクティブの分割パターン */
	private static final Pattern CSP_DIRECTIVE_SPLIT_PATTERN = Pattern.compile("( |\\t)+");

	/**
	 * セキュリティヘッダー値
	 * <p>
	 * セキュリティヘッダーに設定する値を管理する。
	 * </p>
	 */
	public static final class SecurityHeaderValue {
		/** Content-Security-Policyヘッダーを利用するか */
		private boolean useContentSecurityPolicy;
		/** Content-Security-Policy */
		private String contentSecurityPolicy;
		/** X-Content-Type-Options */
		private String xContentTypeOptions = DEFAULT_X_CONTENT_TYPE_OPTIONS;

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
		 */
		public void setUseContentSecurityPolicy(boolean useContentSecurityPolicy) {
			this.useContentSecurityPolicy = useContentSecurityPolicy;
		}

		/**
		 * Content-Security-Policy を利用するかを設定する
		 * @param useContentSecurityPolicy Content-Security-Policy を利用する場合は true、利用しない場合は false
		 * @return 自インスタンス
		 */
		public SecurityHeaderValue useContentSecurityPolicy(boolean useContentSecurityPolicy) {
			setUseContentSecurityPolicy(useContentSecurityPolicy);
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
		 */
		public void setContentSecurityPolicy(String contentSecurityPolicy) {
			this.contentSecurityPolicy = contentSecurityPolicy;
		}

		/**
		 * Content-Security-Policy を設定する
		 * @param contentSecurityPolicy Content-Security-Policy
		 * @return 自インスタンス
		 */
		public SecurityHeaderValue contentSecurityPolicy(String contentSecurityPolicy) {
			setContentSecurityPolicy(contentSecurityPolicy);
			return this;
		}

		/**
		 * X-Content-Type-Options を取得する
		 * @return X-Content-Type-Options
		 */
		public String getXContentTypeOptions() {
			return xContentTypeOptions;
		}

		/**
		 * X-Content-Type-Options を設定する
		 * @param xContentTypeOptions X-Content-Type-Options
		 */
		public void setXContentTypeOptions(String xContentTypeOptions) {
			this.xContentTypeOptions = xContentTypeOptions;
		}

		/**
		 * X-Content-Type-Options を設定する
		 * @param setXContentTypeOptions X-Content-Type-Options
		 * @return 自インスタンス
		 */
		public SecurityHeaderValue xContentTypeOptions(String setXContentTypeOptions) {
			setXContentTypeOptions(setXContentTypeOptions);
			return this;
		}
	}

	/**
	 * プライベートコンストラクタ
	 */
	private SecurityHeaderUtil() {
		// インスタンス化禁止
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
	 * <h3>設定するヘッダー値は以下の通り。<h3>
	 * <ul>
	 * <li>Content-Security-Policy： 設定が有効な場合のみ</li>
	 * <li>X-Content-Type-Options： 無条件設定</li>
	 * </ul>
	 *
	 * @param value セキュリティヘッダー値
	 * @param setHeaderMethod ヘッダー設定メソッド
	 */
	public static void setSecurityHeader(SecurityHeaderValue value, BiConsumer<String, String> setHeaderMethod) {
		if (value.isUseContentSecurityPolicy()) {
			setHeaderMethod.accept(HttpHeaders.CONTENT_SECURITY_POLICY, value.getContentSecurityPolicy());
		}
		setHeaderMethod.accept(HttpHeaders.X_CONTENT_TYPE_OPTIONS, value.getXContentTypeOptions());
	}

	/**
	 * CSPヘッダー値からディレクティブ名を抽出する
	 * <p>
	 * CSPヘッダー値を分割し、ディレクティブ名を抽出してリストで返却します。<br>
	 * ディレクティブ名は小文字に変換されます。<br>
	 * </p>
	 * @param headerValue ヘッダー値
	 * @param delimiter デリミタ
	 * @return 分割後のヘッダー値リスト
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
