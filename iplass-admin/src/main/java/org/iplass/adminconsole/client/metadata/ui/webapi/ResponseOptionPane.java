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
package org.iplass.adminconsole.client.metadata.ui.webapi;

import org.iplass.adminconsole.client.base.i18n.AdminClientMessageUtil;
import org.iplass.adminconsole.client.base.util.SmartGWTUtil;
import org.iplass.mtp.webapi.definition.WebApiDefinition;

import com.smartgwt.client.types.Alignment;
import com.smartgwt.client.widgets.Label;
import com.smartgwt.client.widgets.form.DynamicForm;
import com.smartgwt.client.widgets.form.fields.CheckboxItem;
import com.smartgwt.client.widgets.layout.VLayout;

/**
 * レスポンスオプション設定領域
 * 
 * <h3>以下の項目を設定します。</h3>
 * <ul>
 * <li>{@link WebApiDefinition#setUseCustomContentSecurityPolicy(boolean)}</li>
 * </ul>
 */
public class ResponseOptionPane extends VLayout {
	private DynamicForm form;
	private CheckboxItem useCustomContentSecurityPolicyField;

	public ResponseOptionPane() {
		super();

		Label caption = new Label("Response Option :");
		caption.setHeight(21);

		//レイアウト設定
		setWidth100();
		setHeight(20);
		setMargin(5);
		setMembersMargin(10);
		setAlign(Alignment.LEFT);

		//入力部分
		form = new DynamicForm();
		form.setWidth100();
		form.setHeight100();
		form.setNumCols(2);
		form.setMargin(5);

		useCustomContentSecurityPolicyField = new CheckboxItem("useCustomContentSecurityPolicyField", "Use Custom Content-Security-Policy");
		SmartGWTUtil.addHoverToFormItem(useCustomContentSecurityPolicyField,
				AdminClientMessageUtil.getString("ui_metadata_webapi_ResponseOptionPane_useCustomContentSecurityPolicyFieldTooltip"));

		form.setItems(useCustomContentSecurityPolicyField);

		addMember(caption);
		addMember(form);
	}

	/**
	 * 入力フィールドを検証する
	 * <p>
	 * 検証した結果、true の場合は問題ありません。false の場合は入力値に問題があります。
	 * </p>
	 * @return 検証結果
	 */
	public boolean validate() {
		return form.validate();
	}

	/**
	 * WebApi定義を取得します
	 * @param definition WebApi定義
	 * @return フィールドの設定値反映後のWebApi定義
	 */
	public WebApiDefinition getDefinition(WebApiDefinition definition) {
		definition.setUseCustomContentSecurityPolicy(SmartGWTUtil.getBooleanValue(useCustomContentSecurityPolicyField));
		return definition;
	}

	/**
	 * WebApi定義を設定します
	 * @param definition WebApi定義
	 */
	public void setDefinition(WebApiDefinition definition) {
		useCustomContentSecurityPolicyField.setValue(definition.isUseCustomContentSecurityPolicy());
	}
}
