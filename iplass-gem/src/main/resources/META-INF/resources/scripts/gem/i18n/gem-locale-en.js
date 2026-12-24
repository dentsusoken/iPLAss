/*
 * Copyright (C) 2014 DENTSU SOKEN INC. All Rights Reserved.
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

scriptContext.gem.locale.apendCategory("common");
scriptContext.gem.locale.common.cancel = "Cancel";
scriptContext.gem.locale.common.name = "Name";
scriptContext.gem.locale.common.numcheckMsg = "Please enter a number.";
scriptContext.gem.locale.common.pleaseSelect = "Please Select";
scriptContext.gem.locale.common.requiredMsg = "Please enter {0}.";
scriptContext.gem.locale.common.numFormatErrorMsg = "Please enter a number {0}.";
scriptContext.gem.locale.common.stringFormatErrorMsg = "Please enter A matching string {0}.";
scriptContext.gem.locale.common.dateFormatErrorMsg = "Please enter the date {0} correctly. ({1})";
scriptContext.gem.locale.common.timeFormatErrorMsg = "Please enter the time {0} correctly. ({1})";
scriptContext.gem.locale.common.timestampFormatErrorMsg = "Please enter the date or time {0} correctly. ({1})";
scriptContext.gem.locale.common.maxOfDetailSearchItemsWarningMsg = "The maximum number of search conditions has been reached, so no more can be added.";
scriptContext.gem.locale.common.fixedSearchFilterRequiredMsg = "Please select a routine search condition.";

scriptContext.gem.locale.apendCategory("binary");
scriptContext.gem.locale.binary.deleteLink = "Delete";
scriptContext.gem.locale.binary.failedToFileUpload = "Failed to file upload";
scriptContext.gem.locale.binary.filesLimitOver = "The number of files that can be uploaded is up to the {0} file.";
scriptContext.gem.locale.binary.notVewFlash = "You can not view Flash.";

scriptContext.gem.locale.apendCategory("date");
scriptContext.gem.locale.date.datepickerBtn = "Input from the calendar";
scriptContext.gem.locale.date.timepickerBtn = "Input from the slider";
scriptContext.gem.locale.date.pickerClearBtn = "Clear";
scriptContext.gem.locale.date.validateDateErrMsg = "Please enter the date correctly. ({0})";
scriptContext.gem.locale.date.validateTimeErrMsg = "Please enter the time correctly. ({0})";
scriptContext.gem.locale.date.validateTimestampErrMsg = "Please enter the correct date or time. ({0})";

scriptContext.gem.locale.apendCategory("reference");
scriptContext.gem.locale.reference.deleteBtn = "Delete";
scriptContext.gem.locale.reference.deleteLabel = "Delete";
scriptContext.gem.locale.reference.detail = "Detail";
scriptContext.gem.locale.reference.duplicateData = "Duplicate data.";
scriptContext.gem.locale.reference.notSelectedData = "Target data has not been selected.";
scriptContext.gem.locale.reference.edit = "Edit";
scriptContext.gem.locale.reference.noResult = "Data not found.";
scriptContext.gem.locale.reference.pleaseSelectAny = "Please Select {0}";
scriptContext.gem.locale.reference.specifyCondition = "Please specify a search condition.";

scriptContext.gem.locale.apendCategory("modal");
scriptContext.gem.locale.modal.closeLink = "Close";
scriptContext.gem.locale.modal.maximizeLink = "Maximize";
scriptContext.gem.locale.modal.restoreLink = "Restore";

scriptContext.gem.locale.apendCategory("error");
scriptContext.gem.locale.error.errOccurred = "Error occurred";
scriptContext.gem.locale.error.permissionErrOccurred = "Not logged in (session timeout), or you do not have permission";
scriptContext.gem.locale.error.maintenanceErrOccurred = "This site is for system maintenance, will not be able to provide the service temporarily. \n Please re-accessed from Wait a while.";

scriptContext.gem.locale.apendCategory("pager");
scriptContext.gem.locale.pager.count = "item";
scriptContext.gem.locale.pager.next = "Next";
scriptContext.gem.locale.pager.page = "page";
scriptContext.gem.locale.pager.previous = "Previous";

scriptContext.gem.locale.apendCategory("purge");
scriptContext.gem.locale.purge.line = "Line {0}:{1}";
scriptContext.gem.locale.purge.notSelected = "\"Undo\" or \"Delete from trash\" target data has not been selected yet.";

scriptContext.gem.locale.apendCategory("filter");
scriptContext.gem.locale.filter.fromTo = "-";
scriptContext.gem.locale.filter.EQ = "Equal";
scriptContext.gem.locale.filter.GE = "Greater than and Equal";
scriptContext.gem.locale.filter.GT = "Greater than";
scriptContext.gem.locale.filter.IC = "Match Partially";
scriptContext.gem.locale.filter.IN = "Exact word";
scriptContext.gem.locale.filter.LE = "Less than and Equal";
scriptContext.gem.locale.filter.LT = "Less than";
scriptContext.gem.locale.filter.LW = "End With";
scriptContext.gem.locale.filter.NE = "Not Equal";
scriptContext.gem.locale.filter.NIC = "Not Match";
scriptContext.gem.locale.filter.NL = "Null";
scriptContext.gem.locale.filter.NNL = "Not Null";
scriptContext.gem.locale.filter.RG = "Between";
scriptContext.gem.locale.filter.SW = "Start With";

scriptContext.gem.locale.apendCategory("calendar");
scriptContext.gem.locale.calendar.addItemBottom = "Add Search Item";
scriptContext.gem.locale.calendar.cond = "Conditions";
scriptContext.gem.locale.calendar.filter = "Filter";
scriptContext.gem.locale.calendar.filterAppointButton = "Conditions specified";
scriptContext.gem.locale.calendar.filterCondExist = "Filter conditions have";
scriptContext.gem.locale.calendar.filterReleaseButton = "Release conditions";
scriptContext.gem.locale.calendar.fixedFilter = "Routine Filter";
scriptContext.gem.locale.calendar.keyword = "Keyword";
scriptContext.gem.locale.calendar.search = "Search";
scriptContext.gem.locale.calendar.searchItem = "Search Item";
scriptContext.gem.locale.calendar.withoutEntity = "I removed from the search for {0}";

scriptContext.gem.locale.apendCategory("application");
scriptContext.gem.locale.application.specifyDescription = "Specify a note of the token to be generated.";

scriptContext.gem.locale.apendCategory("quill");
scriptContext.gem.locale.quill.imageUrlPrompt = "Enter the image URL";
scriptContext.gem.locale.quill.imageUrlInvalid = "Specify a valid image URL.";
scriptContext.gem.locale.quill.tableUp = {
	fullCheckboxText: "Insert full width table",
	customBtnText: "Custom",
	confirmText: "Confirm",
	cancelText: "Cancel",
	rowText: "Row",
	colText: "Column",
	notPositiveNumberError: "Please enter a positive integer",
	custom: "Custom",
	clear: "Clear",
	transparent: "Transparent",
	perWidthInsufficient: "The percentage width is insufficient. To complete the operation, the table needs to be converted to a fixed width. Do you want to continue?",
	CopyCell: "Copy cell",
	CutCell: "Cut cell",
	InsertTop: "Insert row above",
	InsertRight: "Insert column right",
	InsertBottom: "Insert row below",
	InsertLeft: "Insert column Left",
	MergeCell: "Merge Cell",
	SplitCell: "Split Cell",
	DeleteRow: "Delete Row",
	DeleteColumn: "Delete Column",
	DeleteTable: "Delete table",
	BackgroundColor: "Set background color",
	BorderColor: "Set border color",
	FreezeRow: "Freeze to this row",
	UnfreezeRow: "Unfreeze",
	FreezeCol: "Freeze to this column",
	UnfreezeCol: "Unfreeze column",
	SwitchWidth: "Switch table width",
	InsertCaption: "Insert table caption",
	ToggleTdBetweenTh: "Toggle td between th",
	ConvertTothead: "Convert to thead",
	ConvertTotfoot: "Convert to tfoot"
};
