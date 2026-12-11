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
import java.util.Locale;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

import org.iplass.mtp.util.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.ws.rs.core.MediaType;

/**
 * セキュリティヘッダー処理を行うユーティリティクラス
 * <p>
 * セキュリティヘッダー設定が有効な場合に、レスポンスへセキュリティヘッダーを設定する。<br>
 * コンテンツタイプの除外設定または呼び出し元の指定に該当しない場合は、設定されたContent-Security-Policyヘッダーを追加し、<br>
 * X-Content-Type-Optionsヘッダーには{@code nosniff}を設定する。<br>
 * </p>
 */
public class SecurityHeaderProcessor {
	/** Content-Security-Policy ヘッダーデフォルト値 */
	public static final String DEFAULT_CONTENT_SECURITY_POLICY = "sandbox; default-src 'none'; style-src 'unsafe-inline'";
	/** X-Content-Type-Options ヘッダーデフォルト値 */
	public static final String DEFAULT_X_CONTENT_TYPE_OPTIONS = "nosniff";

	/** Content-Security-Policy ヘッダー名 */
	private static final String CONTENT_SECURITY_POLICY = "Content-Security-Policy";
	/** X-Content-Type-Options ヘッダー名 */
	private static final String X_CONTENT_TYPE_OPTIONS = "X-Content-Type-Options";
	/** CSPディレクティブの分割パターン */
	private static final Pattern CSP_DIRECTIVE_SPLIT_PATTERN = Pattern.compile("( |\\t)+");

	/** ロガー */
	private static final Logger LOG = LoggerFactory.getLogger(SecurityHeaderProcessor.class);

	/** 設定値 */
	private final Config config;

	/**
	 * コンストラクタ
	 * @param config 設定値
	 */
	public SecurityHeaderProcessor(Config config) {
		this.config = config;
	}

	/**
	 * セキュリティヘッダーを設定する
	 *
	 * @param contentType レスポンスのコンテンツタイプ
	 * @param skipDefaultCsp デフォルトのContent-Security-Policyヘッダーを設定しない場合はtrue
	 * @param setHeader ヘッダーを設定する BiConsumer
	 * @param addHeader ヘッダーを追加する BiConsumer
	 */
	public void setSecurityHeaders(String contentType, boolean skipDefaultCsp, BiConsumer<String, String> setHeader,
			BiConsumer<String, String> addHeader) {
		if (!config.isEnableSecurityHeaders()) {
			return;
		}

		MediaType mediaType = null;
		if (contentType != null) {
			try {
				mediaType = MediaType.valueOf(contentType);
			} catch (IllegalArgumentException e) {
				LOG.warn("Failed to parse contentType: '{}'. Security headers will be set without considering the content type.", contentType, e);
				mediaType = null;
			}
		}

		setSecurityHeaders(mediaType, skipDefaultCsp, setHeader, addHeader);
	}

	/**
	 * セキュリティヘッダーを設定する
	 *
	 * @param mediaType レスポンスのコンテンツタイプ
	 * @param skipDefaultCsp デフォルトのContent-Security-Policyヘッダーを設定しない場合はtrue
	 * @param setHeader ヘッダーを設定する BiConsumer
	 * @param addHeader ヘッダーを追加する BiConsumer
	 */
	public void setSecurityHeaders(MediaType mediaType, boolean skipDefaultCsp, BiConsumer<String, String> setHeader,
			BiConsumer<String, String> addHeader) {
		if (!config.isEnableSecurityHeaders()) {
			return;
		}

		var contentTypeString = mediaType != null ? mediaType.getType() + "/" + mediaType.getSubtype() : null;

		var useContentSecurityPolicy = !(skipDefaultCsp
				|| (contentTypeString != null && config.getExcludedContentTypes()
						.contains(contentTypeString.toLowerCase(Locale.ROOT))));

		setSecurityHeader(setHeader, addHeader, useContentSecurityPolicy);
	}

	/**
	 * Content-Security-Policy の値をチェックする
	 * <p>
	 * Service-Config の初期化時に設定された値を検査するために利用することを想定しています。<br>
	 * 検査対象の値が空・空白もしくは<code>sandbox</code>ディレクティブが含まれない場合に警告ログを出力します。
	 * </p>
	 * @param clazz 設定を行っているServiceクラス
	 * @param propertyName Serviceで設定を行っているプロパティ名
	 */
	public void checkContentSecurityPolicy(Class<?> clazz, String propertyName) {
		if (!config.isEnableSecurityHeaders()) {
			return;
		}

		var cspDirectives = extractCspHeaderDirective(config.getDefaultContentSecurityPolicy());

		if (!cspDirectives.stream()
				.anyMatch(s -> "sandbox".equals(s))) {
			LOG.warn(
					"The Content-Security-Policy setting for the `{}` property of the `{}` class is either not configured or does not contain the `sandbox` setting. (Configuration value: '{}')",
					propertyName, clazz.getSimpleName(), config.getDefaultContentSecurityPolicy());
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
	 * @param setHeader ヘッダーを設定する BiConsumer
	 * @param addHeader ヘッダーを追加する BiConsumer
	 * @param useContentSecurityPolicy Content-Security-Policy ヘッダーを設定するかどうか
	 */
	private void setSecurityHeader(BiConsumer<String, String> setHeader, BiConsumer<String, String> addHeader, boolean useContentSecurityPolicy) {
		if (useContentSecurityPolicy) {
			addHeader.accept(CONTENT_SECURITY_POLICY, config.getDefaultContentSecurityPolicy());
		}
		setHeader.accept(X_CONTENT_TYPE_OPTIONS, DEFAULT_X_CONTENT_TYPE_OPTIONS);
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
	private List<String> extractCspHeaderDirective(String headerValue) {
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
					.map(v -> v.toLowerCase(Locale.ROOT))
					.forEach(name -> {
						if (!directiveNames.contains(name)) {
							directiveNames.add(name);
						}
					});
		}

		return directiveNames;
	}

	/**
	 * セキュリティヘッダー設定値
	 * <p>
	 * 機能を利用するための不変な設定値を保持するクラスです。
	 * </p>
	 */
	public static class Config {
		/** セキュリティヘッダー設定を有効にするかどうか */
		private final boolean enableSecurityHeaders;
		/** Content-Security-Policy ヘッダーのデフォルト値 */
		private final String defaultContentSecurityPolicy;
		/** 除外するコンテンツタイプのセット */
		private final Set<String> excludedContentTypes;

		/**
		 * プライベートコンストラクタ
		 * @param builder ビルダー
		 */
		private Config(Builder builder) {
			this.enableSecurityHeaders = builder.enableSecurityHeaders;
			this.defaultContentSecurityPolicy = builder.defaultContentSecurityPolicy;
			this.excludedContentTypes = builder.excludedContentTypes;

		}

		/**
		 * セキュリティヘッダー設定を有効にするかどうかを取得する
		 * @return セキュリティヘッダー設定を有効にするかどうか
		 */
		public boolean isEnableSecurityHeaders() {
			return enableSecurityHeaders;
		}

		/**
		 * Content-Security-Policy ヘッダーのデフォルト値を取得する
		 * @return Content-Security-Policy ヘッダーのデフォルト値
		 */
		public String getDefaultContentSecurityPolicy() {
			return defaultContentSecurityPolicy;
		}

		/**
		 * 除外するコンテンツタイプのセットを取得する
		 * @return 除外するコンテンツタイプのセット
		 */
		public Set<String> getExcludedContentTypes() {
			return excludedContentTypes;
		}

		/**
		 * {@link Config} のビルダークラス
		 */
		public static class Builder {
			/** セキュリティヘッダー設定を有効にするかどうか */
			private boolean enableSecurityHeaders;
			/** Content-Security-Policy ヘッダーのデフォルト値 */
			private String defaultContentSecurityPolicy;
			/** 除外するコンテンツタイプのセット */
			private Set<String> excludedContentTypes;

			/**
			 * セキュリティヘッダー設定を有効にするかどうかを設定する
			 * <p>
			 * true に設定した場合に、セキュリティヘッダーの設定が有効になります。<br>
			 * 設定されるヘッダーは、{@link SecurityHeaderProcessor} を確認してください。<br>
			 * false に設定した場合は、セキュリティヘッダーの設定は行われません。
			 * </p>
			 * @param enableSecurityHeaders セキュリティヘッダー設定を有効にするかどうか
			 * @return 自インスタンス
			 */
			public Builder enableSecurityHeaders(boolean enableSecurityHeaders) {
				this.enableSecurityHeaders = enableSecurityHeaders;
				return this;
			}

			/**
			 * Content-Security-Policy ヘッダーのデフォルト値を設定する
			 * @param defaultContentSecurityPolicy Content-Security-Policy ヘッダーのデフォルト値
			 * @return 自インスタンス
			 */
			public Builder defaultContentSecurityPolicy(String defaultContentSecurityPolicy) {
				this.defaultContentSecurityPolicy = defaultContentSecurityPolicy;
				return this;
			}

			/**
			 * 除外するコンテンツタイプのセットを設定する
			 * <p>
			 * 設定されたコンテンツタイプは、Content-Security-Policyの設定対象から除外されます。<br>
			 * X-Content-Type-Optionsヘッダーは、除外設定に関わらず無条件で設定されます。<br>
			 * 設定されるコンテンツタイプは、MediaType で定義されている形式で指定してください。<br>
			 * </p>
			 * @param excludedContentTypes 除外するコンテンツタイプセット
			 * @return 自インスタンス
			 */
			public Builder excludedContentTypes(Set<String> excludedContentTypes) {
				this.excludedContentTypes = excludedContentTypes;
				return this;
			}

			/**
			 * {@link Config} インスタンスを生成する
			 * @return {@link Config} インスタンス
			 */
			public Config build() {
				if (defaultContentSecurityPolicy == null) {
					defaultContentSecurityPolicy = DEFAULT_CONTENT_SECURITY_POLICY;
				}
				if (excludedContentTypes == null) {
					excludedContentTypes = Collections.emptySet();
				}
				return new Config(this);
			}
		}
	}
}
