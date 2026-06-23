/**
 * Vditor Markdown 编辑器集成
 * 支持三种模式：即时渲染(IR, Typora风格) / 所见即所得(WYSIWYG) / 分屏预览(SV)
 */
$(function () {

    window.editormdLocales = {
        'zh-CN': {
            placeholder: '支持 Markdown 编辑，即时渲染，所见即所得...',
            contentUnsaved: '编辑内容未保存，需要保存吗？',
            noDocNeedPublish: '没有需要发布的文档',
            loadDocFailed: '文档加载失败',
            fetchDocFailed: '获取当前文档信息失败',
            cannotAddToEmptyNode: '空节点不能添加内容',
            overrideModified: '文档已被其他人修改确定覆盖已存在的文档吗？',
            confirm: '确定',
            cancel: '取消',
            contentsNameEmpty: '目录名称不能为空',
            addDoc: '添加文档',
            edit: '编辑',
            delete: '删除',
            loadFailed: '加载失败请重试',
            tplNameEmpty: '模板名称不能为空',
            tplContentEmpty: '模板内容不能为空',
            saveSucc: '保存成功',
            serverExcept: '服务器异常',
            paramName: '参数名称',
            paramType: '参数类型',
            example: '示例值',
            remark: '备注',
            save: '保存 (Ctrl+S)',
            back: '返回',
            publish: '发布',
            sidebar: '目录',
            history: '历史',
            template: '模板',
            wordToHtml: 'Word 转 Markdown',
            htmlToMarkdown: 'HTML 转 Markdown',
            drawio: '绘图',
            jsonToTable: 'JSON 转表格',
            attachment: '附件',
            tools: '工具',
            saveTemplate: '保存为模板',
        },
        'en': {
            placeholder: 'Supports Markdown editing, live preview, WYSIWYG...',
            contentUnsaved: 'The edited content is not saved, need to save it?',
            noDocNeedPublish: 'No Document need to be publish',
            loadDocFailed: 'Load Document failed',
            fetchDocFailed: 'Fetch Document info failed',
            cannotAddToEmptyNode: 'Cannot add content to empty node',
            overrideModified: 'The document has been modified by someone else, are you sure to overwrite the document?',
            confirm: 'Confirm',
            cancel: 'Cancel',
            contentsNameEmpty: 'Document Name cannot be empty',
            addDoc: 'Add Document',
            edit: 'Edit',
            delete: 'Delete',
            loadFailed: 'Failed to load, please try again',
            tplNameEmpty: 'Template name cannot be empty',
            tplContentEmpty: 'Template content cannot be empty',
            saveSucc: 'Save success',
            serverExcept: 'Server Exception',
            paramName: 'Parameter',
            paramType: 'Type',
            example: 'Example',
            remark: 'Remark',
            save: 'Save (Ctrl+S)',
            back: 'Back',
            publish: 'Publish',
            sidebar: 'Sidebar',
            history: 'History',
            template: 'Template',
            wordToHtml: 'Word to Markdown',
            htmlToMarkdown: 'HTML to Markdown',
            drawio: 'Draw.io',
            jsonToTable: 'JSON to Table',
            attachment: 'Attachment',
            tools: 'Tools',
            saveTemplate: 'Save as Template',
        }
    };
    var locales = window.editormdLocales[window.lang];

    // ==================== 辅助函数 ====================

    function backWard() {
        if (document.referrer == "") {
            window.location.href = window.location.origin;
            return;
        }
        window.location.href = document.referrer;
    }

    function releaseDocument() {
        if (Object.prototype.toString.call(window.documentCategory) === '[object Array]' && window.documentCategory.length > 0) {
            if ($("#markdown-save").hasClass('change')) {
                var confirm_result = confirm(locales.contentUnsaved);
                if (confirm_result) {
                    saveDocument(false, releaseBook);
                    return;
                }
            }
            releaseBook();
            return;
        }
        layer.msg(locales.noDocNeedPublish);
    }

    function siderChange() {
        $("#manualCategory").toggle(0, "swing", function () {
            var $then = $("#manualEditorContainer");
            var left = parseInt($then.css("left"));
            if (left > 0) {
                window.editorContainerLeft = left;
                $then.css("left", "0");
            } else {
                $then.css("left", window.editorContainerLeft + "px");
            }
            // Vditor 没有 resize 方法，通过窗口 resize 事件触发重绘
            $(window).trigger('resize');
        });
    }

    function showHistory() {
        window.documentHistory();
    }

    // ==================== 上传处理 ====================

    function handleFileUpload(file, callback) {
        var formData = new FormData();
        formData.append("editormd-file-file", file);
        var layerIndex = 0;

        $.ajax({
            url: window.fileUploadURL,
            type: "POST",
            dataType: "json",
            data: formData,
            processData: false,
            contentType: false,
            beforeSend: function () {
                layerIndex = layer.load(1, { shade: [0.1, '#fff'] });
            },
            error: function () {
                layer.close(layerIndex);
                layer.msg(locales.uploadFailed || 'Upload failed');
            },
            success: function (data) {
                layer.close(layerIndex);
                if (data.errcode !== 0) {
                    layer.msg(data.message);
                } else {
                    callback(data.url || data.data);
                }
            }
        });
    }

    // ==================== 保存文档 ====================

    function saveDocument($is_cover, callback) {
        var index = null;
        var node = window.selectNode;
        var content = window.editor.getValue();
        var html = window.editor.getHTML();
        var version = "";

        if (!node) {
            layer.msg(locales.fetchDocFailed);
            return;
        }
        if (node.a_attr && node.a_attr.disabled) {
            layer.msg(locales.cannotAddToEmptyNode);
            return;
        }

        var doc_id = parseInt(node.id);

        for (var i in window.documentCategory) {
            var item = window.documentCategory[i];
            if (item.id === doc_id) {
                version = item.version;
                break;
            }
        }
        $.ajax({
            beforeSend: function () {
                index = layer.load(1, { shade: [0.1, '#fff'] });
                window.saveing = true;
            },
            url: window.saveURL || window.editURL,
            data: { "id": doc_id, "docName": node.text, "markdown": content, "content": html },
            type: "post",
            timeout: 30000,
            dataType: "json",
            success: function (res) {
                if (res.errcode === 0) {
                    resetEditorChanged(false);
                    var newVersion = res.data && res.data.version;
                    for (var i in window.documentCategory) {
                        var item = window.documentCategory[i];
                        if (item.id === doc_id) {
                            if (newVersion) window.documentCategory[i].version = newVersion;
                            break;
                        }
                    }
                    $.each(window.documentCategory, function (i, item) {
                        if (item.id === doc_id) {
                            if (newVersion) window.documentCategory[i].version = newVersion;
                        }
                    });
                    if (typeof callback === "function") {
                        callback();
                    }
                } else if (res.errcode === 6005) {
                    var confirmIndex = layer.confirm(locales.overrideModified, {
                        btn: [locales.confirm, locales.cancel]
                    }, function () {
                        layer.close(confirmIndex);
                        saveDocument(true, callback);
                    });
                } else {
                    layer.msg(res.message);
                }
            },
            error: function (XMLHttpRequest, textStatus, errorThrown) {
                layer.msg(locales.serverExcept + errorThrown);
            },
            complete: function () {
                layer.close(index);
                window.saveing = false;
            }
        });
    }

    function resetEditorChanged($is_change) {
        if ($is_change && !window.isLoad) {
            $("#markdown-save").removeClass('disabled').addClass('change');
        } else {
            $("#markdown-save").removeClass('change').addClass('disabled');
        }
        window.isLoad = false;
    }

    // ==================== 加载文档 ====================

    window.loadDocument = function ($node) {
        var index = layer.load(1, { shade: [0.1, '#fff'] });

        $.get(window.editURL + $node.node.id).done(function (res) {
            layer.close(index);

            if (res.errcode === 0) {
                window.isLoad = true;
                try {
                    window.editor.setValue(res.data.markdown || '');
                } catch (e) {
                    console.log(e);
                }
                var docId = res.data.id || res.data.doc_id;
                var parentId = res.data.parentId !== undefined ? res.data.parentId : res.data.parent_id;
                var docName = res.data.docName || res.data.doc_name;
                var node = { "id": docId, 'parent': (!parentId || parentId === 0) ? '#' : parentId, "text": docName, "identify": res.data.identify, "version": res.data.version || 0 };
                pushDocumentCategory(node);
                window.selectNode = node;
                pushVueLists(res.data.attach || []);
                setLastSelectNode($node);
            } else {
                layer.msg(locales.loadDocFailed);
            }
        }).fail(function () {
            layer.close(index);
            layer.msg(locales.loadDocFailed);
        });
    };

    // ==================== 初始化 Vditor ====================

    // 上传响应格式化：将服务器响应 {errcode:0, data:"url"} 转为 Vditor 期望格式
    function formatUploadResponse(files, responseText) {
        try {
            var res = JSON.parse(responseText);
            var succMap = {};
            if (res.errcode === 0 && res.data) {
                succMap[files[0].name] = res.data;
            }
            return JSON.stringify({
                msg: '',
                code: res.errcode === 0 ? 0 : 1,
                data: {
                    errFiles: res.errcode !== 0 ? [files[0].name] : [],
                    succMap: succMap
                }
            });
        } catch (e) {
            return JSON.stringify({
                msg: 'Upload failed',
                code: 1,
                data: { errFiles: [files[0].name], succMap: {} }
            });
        }
    }

    // Vditor 工具栏配置
    var vditorToolbar = [
        {
            name: 'back',
            tip: locales.back,
            tipPosition: 's',
            icon: '<svg viewBox="0 0 24 24"><path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z" fill="currentColor"/></svg>',
            click: backWard
        },
        {
            name: 'save',
            tip: locales.save,
            tipPosition: 's',
            hotkey: '⌘S',
            icon: '<svg viewBox="0 0 24 24"><path d="M17 3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V7l-4-4zm-5 16c-1.66 0-3-1.34-3-3s1.34-3 3-3 3 1.34 3 3-1.34 3-3 3zm3-10H5V5h10v4z" fill="currentColor"/></svg>',
            click: function () { saveDocument(false); }
        },
        {
            name: 'publish',
            tip: locales.publish,
            tipPosition: 's',
            icon: '<svg viewBox="0 0 24 24"><path d="M9 16h6v-6h4l-7-7-7 7h4zm-4 2h14v2H5z" fill="currentColor"/></svg>',
            click: releaseDocument
        },
        '|',
        'undo', 'redo', '|',
        'bold', 'italic', 'strike', '|',
        'headings', 'quote', 'list', 'ordered-list', 'check', '|',
        'code', 'inline-code', '|',
        'link', 'upload', 'table', '|',
        {
            name: 'drawio',
            tip: locales.drawio,
            tipPosition: 'n',
            icon: '<svg viewBox="0 0 24 24"><path d="M3 3h18v18H3V3zm16 16V5H5v14h14zM7 7h4v4H7V7zm6 0h4v2h-4V7zm0 4h4v2h-4v-2zm-6 2h4v4H7v-4zm6 0h4v4h-4v-4z" fill="currentColor"/></svg>',
            click: function () {
                layer.msg('Draw.io 功能将在后续版本支持');
            }
        },
        {
            name: 'jsonToTable',
            tip: locales.jsonToTable,
            tipPosition: 'n',
            icon: '<svg viewBox="0 0 24 24"><path d="M3 3h18v4H3V3zm0 7h18v4H3v-4zm0 7h18v4H3v-4z" fill="currentColor"/></svg>',
            click: function () {
                $("#convertJsonToTableModal").modal("show");
            }
        },
        '|',
        {
            name: 'tools',
            tip: locales.tools,
            tipPosition: 'n',
            icon: '<svg viewBox="0 0 24 24"><path d="M22.7 19l-9.1-9.1c.9-2.3.4-5-1.5-6.9-2-2-5-2.4-7.4-1.3L9 6 6 9 1.6 4.7C.4 7.1.9 10.1 2.9 12.1c1.9 1.9 4.6 2.4 6.9 1.5l9.1 9.1c.4.4 1 .4 1.4 0l2.3-2.3c.5-.4.5-1.1.1-1.4z" fill="currentColor"/></svg>',
            click: function () {
                // 工具子菜单通过模态框实现
                layer.open({
                    type: 1,
                    title: locales.tools,
                    area: ['300px', '200px'],
                    content: '<div style="padding:20px"><button class="btn btn-default btn-block" id="vditorWordToHtml"><i class="fa fa-file-word-o"></i> ' + locales.wordToHtml + '</button><br/><button class="btn btn-default btn-block" id="vditorHtmlToMarkdown"><i class="fa fa-html5"></i> ' + locales.htmlToMarkdown + '</button></div>',
                    success: function (layero, index) {
                        $('#vditorWordToHtml').on('click', function () {
                            layer.close(index);
                            var converter = new WordToHtmlConverter();
                            converter.handleFileSelect(function (response) {
                                if (response.messages.length) {
                                    var messages = response.messages.map(function (item) { return item.message + "<br/>"; }).join('\n');
                                    layer.msg(messages);
                                }
                                converter.replaceHtmlBase64(response.value).then(function (html) {
                                    window.editor.insertValue(html);
                                });
                            });
                        });
                        $('#vditorHtmlToMarkdown').on('click', function () {
                            layer.close(index);
                            var converter = new HtmlToMarkdownConverter();
                            converter.handleFileSelect(function (response) {
                                window.editor.insertValue(response);
                            });
                        });
                    }
                });
            }
        },
        {
            name: 'template',
            tip: locales.template,
            tipPosition: 'n',
            icon: '<svg viewBox="0 0 24 24"><path d="M14 2H6c-1.1 0-1.99.9-1.99 2L4 20c0 1.1.89 2 1.99 2H18c1.1 0 2-.9 2-2V8l-6-6zm2 16H8v-2h8v2zm0-4H8v-2h8v2zm-3-5V3.5L18.5 9H13z" fill="currentColor"/></svg>',
            click: function () {
                $("#documentTemplateModal").modal("show");
            }
        },
        '|',
        {
            name: 'sidebar',
            tip: locales.sidebar,
            tipPosition: 'n',
            icon: '<svg viewBox="0 0 24 24"><path d="M4 21h16c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2zM4 5h6v14H4V5zm16 14H12V5h8v14z" fill="currentColor"/></svg>',
            click: siderChange
        },
        {
            name: 'history',
            tip: locales.history,
            tipPosition: 'n',
            icon: '<svg viewBox="0 0 24 24"><path d="M13 3c-4.97 0-9 4.03-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68-.79-4.94-2.06l-1.42 1.42C8.27 19.99 10.51 21 13 21c4.97 0 9-4.03 9-9s-4.03-9-9-9zm-1 5v5l4.28 2.54.72-1.21-3.5-2.08V8H12z" fill="currentColor"/></svg>',
            click: showHistory
        },
        {
            name: 'attachment',
            tip: locales.attachment,
            tipPosition: 'n',
            icon: '<svg viewBox="0 0 24 24"><path d="M16.5 6v11.5c0 2.21-1.79 4-4 4s-4-1.79-4-4V5c0-1.38 1.12-2.5 2.5-2.5s2.5 1.12 2.5 2.5v10.5c0 .55-.45 1-1 1s-1-.45-1-1V6H10v9.5c0 1.38 1.12 2.5 2.5 2.5s2.5-1.12 2.5-2.5V5c0-2.21-1.79-4-4-4S7 2.79 7 5v12.5c0 3.04 2.46 5.5 5.5 5.5s5.5-2.46 5.5-5.5V6h-1.5z" fill="currentColor"/></svg>',
            click: function () {
                $("#uploadAttachModal").modal("show");
            }
        },
        '|',
        'edit-mode', 'preview', 'fullscreen', 'outline', '|',
        'code-theme', 'export'
    ];

    // 初始化 Vditor
    window.editor = null;

    function initVditor() {
        var config = {
            mode: 'ir',                   // 默认即时渲染模式（Typora 风格）
            height: '100%',
            width: '100%',
            placeholder: locales.placeholder,
            toolbar: vditorToolbar,
            toolbarConfig: {
                pin: true                  // 工具栏固定
            },
            counter: {
                enable: true,
                type: 'text'               // 字数统计
            },
            outline: {
                enable: false              // 大纲在工具栏中手动开启
            },
            preview: {
                markdown: {
                    codeBlockPreview: true
                }
            },
            upload: {
                url: window.imageUploadURL,
                fieldName: 'editormd-file-file',
                format: formatUploadResponse,
                success: function (editor, msg) {
                    // 上传成功回调，Vditor 会自动插入图片
                }
            },
            input: function (value) {
                resetEditorChanged(true);
            },
            after: function () {
                openLastSelectedNode();
            }
        };

        try {
            window.editor = new Vditor('vditorEditor', config);
        } catch (e) {
            console.error('Vditor initialization failed:', e);
            layer.msg('编辑器初始化失败');
        }
    }

    // 延迟初始化以确保 DOM 就绪
    setTimeout(initVditor, 100);

    // ==================== 文档目录树 ====================

    $("#sidebar").jstree({
        'plugins': ["wholerow", "types", 'dnd', 'contextmenu'],
        "types": {
            "default": {
                "icon": false
            }
        },
        'core': {
            'check_callback': true,
            "multiple": false,
            'animation': 0,
            "data": window.documentCategory
        },
        "contextmenu": {
            show_at_node: false,
            select_node: false,
            "items": {
                "添加文档": {
                    "separator_before": false,
                    "separator_after": true,
                    "_disabled": false,
                    "label": locales.addDoc,
                    "icon": "fa fa-plus",
                    "action": function (data) {
                        var inst = $.jstree.reference(data.reference),
                            node = inst.get_node(data.reference);
                        openCreateCatalogDialog(node);
                    }
                },
                "编辑": {
                    "separator_before": false,
                    "separator_after": true,
                    "_disabled": false,
                    "label": locales.edit,
                    "icon": "fa fa-edit",
                    "action": function (data) {
                        var inst = $.jstree.reference(data.reference);
                        var node = inst.get_node(data.reference);
                        openEditCatalogDialog(node);
                    }
                },
                "删除": {
                    "separator_before": false,
                    "separator_after": true,
                    "_disabled": false,
                    "label": locales.delete,
                    "icon": "fa fa-trash-o",
                    "action": function (data) {
                        var inst = $.jstree.reference(data.reference);
                        var node = inst.get_node(data.reference);
                        openDeleteDocumentDialog(node);
                    }
                }
            }
        }
    }).on("ready.jstree", function () {
        window.treeCatalog = $("#sidebar").jstree(true);
    }).on('select_node.jstree', function (node, selected) {
        if ($("#markdown-save").hasClass('change')) {
            if (confirm(locales.contentUnsaved)) {
                saveDocument(false, function () {
                    loadDocument(selected);
                });
                return true;
            }
        }
        if (selected.node.a_attr && selected.node.a_attr.disabled) {
            selected.instance.toggle_node(selected.node);
            return false;
        }
        loadDocument(selected);
    }).on("move_node.jstree", jstree_save).on("delete_node.jstree", function ($node, $parent) {
        openLastSelectedNode();
    });

    // ==================== 文档模板 ====================

    $("#documentTemplateModal").on("click", ".section>a[data-type]", function () {
        var $this = $(this).attr("data-type");
        if ($this === "customs") {
            $("#displayCustomsTemplateModal").modal("show");
            return;
        }
        var body = $("#template-" + $this).html();
        if (body) {
            window.isLoad = true;
            window.editor.setValue(body);
            resetEditorChanged(true);
        }
        $("#documentTemplateModal").modal('hide');
    });

    /**
     * 展示自定义模板列表
     */
    $("#displayCustomsTemplateModal").on("show.bs.modal", function () {
        window.sessionStorage.setItem("displayCustomsTemplateList", $("#displayCustomsTemplateList").html());
        var index;
        $.ajax({
            beforeSend: function () { index = layer.load(1, { shade: [0.1, '#fff'] }); },
            url: window.template.listUrl,
            data: { "identify": window.book.identify },
            type: "POST",
            dataType: "html",
            success: function ($res) { $("#displayCustomsTemplateList").html($res); },
            error: function () { layer.msg(locales.loadFailed); },
            complete: function () { layer.close(index); }
        });
        $("#documentTemplateModal").modal("hide");
    }).on("hidden.bs.modal", function () {
        var cache = window.sessionStorage.getItem("displayCustomsTemplateList");
        $("#displayCustomsTemplateList").html(cache);
    });

    /**
     * 保存为模板
     */
    $("#saveTemplateForm").ajaxForm({
        beforeSubmit: function () {
            var doc_name = $.trim($("#templateName").val());
            if (doc_name === "") {
                return showError(locales.tplNameEmpty, "#saveTemplateForm .show-error-message");
            }
            var content = $("#saveTemplateForm").find("input[name='content']").val();
            if (content === "") {
                return showError(locales.tplContentEmpty, "#saveTemplateForm .show-error-message");
            }
            $("#btnSaveTemplate").button("loading");
            return true;
        },
        success: function ($res) {
            if ($res.errcode === 0) {
                $("#saveTemplateModal").modal("hide");
                layer.msg(locales.saveSucc);
            } else {
                return showError($res.message, "#saveTemplateForm .show-error-message");
            }
        },
        complete: function () { $("#btnSaveTemplate").button("reset"); }
    });

    $("#saveTemplateModal").on("show.bs.modal", function () {
        window.sessionStorage.setItem("saveTemplateModal", $(this).find(".modal-body").html());
        var content = window.editor.getValue();
        $("#saveTemplateForm").find("input[name='content']").val(content);
        $("#saveTemplateForm .show-error-message").html("");
    }).on("hidden.bs.modal", function () {
        $(this).find(".modal-body").html(window.sessionStorage.getItem("saveTemplateModal"));
    });

    /**
     * 插入自定义模板
     */
    $("#displayCustomsTemplateList").on("click", ".btn-insert", function () {
        var templateId = $(this).attr("data-id");
        $.ajax({
            url: window.template.getUrl,
            data: { "identify": window.book.identify, "template_id": templateId },
            dataType: "json",
            type: "get",
            success: function ($res) {
                if ($res.errcode !== 0) { layer.msg($res.message); return; }
                window.isLoad = true;
                window.editor.setValue($res.data.template_content);
                resetEditorChanged(true);
                $("#displayCustomsTemplateModal").modal("hide");
            },
            error: function () { layer.msg(locales.serverExcept); }
        });
    }).on("click", ".btn-delete", function () {
        var $then = $(this);
        var templateId = $then.attr("data-id");
        $then.button("loading");
        $.ajax({
            url: window.template.deleteUrl,
            data: { "identify": window.book.identify, "template_id": templateId },
            dataType: "json",
            type: "post",
            success: function ($res) {
                if ($res.errcode !== 0) { layer.msg($res.message); }
                else { $then.parents("tr").empty().remove(); }
            },
            error: function () { layer.msg(locales.serverExcept); },
            complete: function () { $then.button("reset"); }
        });
    });

    // ==================== 新建文档 ====================

    $("#addDocumentForm").ajaxForm({
        beforeSubmit: function () {
            var doc_name = $.trim($("#documentName").val());
            if (doc_name === "") {
                return showError(locales.contentsNameEmpty, "#add-error-message");
            }
            $("#btnSaveDocument").button("loading");
            return true;
        },
        success: function (res) {
            if (res.errcode === 0) {
                var docId2 = res.data.id || res.data.doc_id;
                var parentId2 = res.data.parentId !== undefined ? res.data.parentId : res.data.parent_id;
                var docName2 = res.data.docName || res.data.doc_name;
                var isOpen2 = res.data.isOpen !== undefined ? res.data.isOpen : res.data.is_open;
                var data = {
                    "id": docId2,
                    'parent': (!parentId2 || parentId2 === 0) ? '#' : parentId2,
                    "text": docName2,
                    "identify": res.data.identify,
                    "version": res.data.version || 0,
                    state: { opened: isOpen2 == 1 },
                    a_attr: { is_open: isOpen2 == 1 }
                };
                var node = window.treeCatalog.get_node(data.id);
                if (node) {
                    window.treeCatalog.rename_node({ "id": data.id }, data.text);
                    $("#sidebar").jstree(true).get_node(data.id).a_attr.is_open = data.state.opened;
                } else {
                    window.treeCatalog.create_node(data.parent, data);
                    window.treeCatalog.deselect_all();
                    window.treeCatalog.select_node(data);
                }
                pushDocumentCategory(data);
                $("#markdown-save").removeClass('change').addClass('disabled');
                $("#addDocumentModal").modal('hide');
            } else {
                showError(res.message, "#add-error-message");
            }
            $("#btnSaveDocument").button("reset");
        }
    });

    // ==================== JSON 转表格 ====================

    function foreachJson(jsonObj, preKey) {
        function getValueType(value) {
            if (value === null) return 'null';
            if (Array.isArray(value)) return 'array';
            if (typeof value === 'object') return 'object';
            return typeof value;
        }

        var result = [];
        for (var key in jsonObj) {
            if (!jsonObj.hasOwnProperty(key)) continue;
            var value = jsonObj[key];
            var fullKey = preKey ? preKey + '.' + key : key;
            var valueType = getValueType(value);

            if (typeof value === 'object' && value !== null && !Array.isArray(value)) {
                result.push({ key: fullKey, type: 'object', value: '-' });
                result = result.concat(foreachJson(value, fullKey));
            } else if (Array.isArray(value) && value.length > 0 && typeof value[0] === 'object') {
                result.push({ key: fullKey + '[0]', type: 'object', value: '-' });
                result = result.concat(foreachJson(value[0], fullKey + '[0]'));
            } else {
                result.push({ key: fullKey, type: valueType, value: Array.isArray(value) ? JSON.stringify(value) : String(value) });
            }
        }
        return result;
    }

    $("#btnInsertTable").on("click", function () {
        var content = $("#jsonContent").val();
        if (content !== "") {
            try {
                var jsonObj = $.parseJSON(content);
                var data = foreachJson(jsonObj, "");
                var table = "| " + locales.paramName
                    + "  | " + locales.paramType
                    + " | " + locales.example
                    + "  |  " + locales.remark
                    + " |\n| ------------ | ------------ | ------------ | ------------ |\n";
                $.each(data, function (i, item) {
                    table += "|" + item.key + "|" + item.type + "|" + item.value + "| |\n";
                });
                window.isLoad = true;
                window.editor.insertValue(table);
                resetEditorChanged(true);
            } catch (e) {
                showError("JSON 格式错误:" + e.toString(), "#json-error-message");
                return;
            }
        }
        $("#convertJsonToTableModal").modal("hide");
    });

    $("#convertJsonToTableModal").on("hidden.bs.modal", function () {
        $("#jsonContent").val("");
    }).on("shown.bs.modal", function () {
        $("#jsonContent").focus();
    });

    // ==================== 键盘快捷键 ====================

    document.addEventListener('keydown', function (event) {
        if ((event.ctrlKey || event.metaKey) && event.key === 's') {
            event.preventDefault();
            saveDocument(false);
        }
    });

    // ==================== Vditor 模式切换事件 ====================
    // 监听用户通过工具栏切换编辑模式
    var observer = new MutationObserver(function () {
        // Vditor 模式切换后自动调整尺寸
        $(window).trigger('resize');
    });
    var vditorEl = document.getElementById('vditorEditor');
    if (vditorEl) {
        observer.observe(vditorEl, { childList: true, subtree: false });
    }
});
