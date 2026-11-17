/* 修改物流单页面：点击按钮选择 Excel 文件 → 交由后端处理 → 下载结果文件 */
(function () {
    'use strict';

    var API = '/tool/excel/update-logistics';

    var modifyBtn = document.getElementById('modifyBtn');
    var fileInput = document.getElementById('fileInput');
    var fileNameEl = document.getElementById('fileName');
    var statusEl = document.getElementById('status');

    function setStatus(type, text) {
        statusEl.className = type === 'idle' ? 'status' : 'status status-' + type;
        statusEl.textContent = text;
    }

    function resolveFileName(disposition) {
        var fallback = '修改物流单结果.xlsx';
        if (!disposition) {
            return fallback;
        }
        var utf8 = /filename\*\s*=\s*UTF-8''([^;]+)/i.exec(disposition);
        if (utf8) {
            try {
                return decodeURIComponent(utf8[1].replace(/^'+|'+$/g, ''));
            } catch (e) {
                return fallback;
            }
        }
        var plain = /filename\s*=\s*([^;]+)/i.exec(disposition);
        return plain ? plain[1].replace(/^'+|'+$/g, '') : fallback;
    }

    function upload(file) {
        var formData = new FormData();
        formData.append('file', file);
        modifyBtn.disabled = true;
        setStatus('loading', '处理中，请稍候…');

        fetch(API, {method: 'POST', body: formData})
            .then(function (response) {
                if (!response.ok) {
                    return response.json().catch(function () { return {}; })
                        .then(function (result) {
                            throw new Error(result.msg || ('处理失败（HTTP ' + response.status + '）'));
                        });
                }
                return response.blob().then(function (blob) {
                    var url = URL.createObjectURL(blob);
                    var link = document.createElement('a');
                    link.href = url;
                    link.download = resolveFileName(response.headers.get('Content-Disposition'));
                    document.body.appendChild(link);
                    link.click();
                    document.body.removeChild(link);
                    setTimeout(function () { URL.revokeObjectURL(url); }, 1000);
                    setStatus('success', '处理完成，已开始下载结果文件');
                });
            })
            .catch(function (error) {
                setStatus('error', error.message || '请求失败，请确认服务已启动');
            })
            .then(function () {
                modifyBtn.disabled = false;
            });
    }

    modifyBtn.addEventListener('click', function () {
        fileInput.value = '';
        fileInput.click();
    });

    fileInput.addEventListener('change', function () {
        var file = fileInput.files && fileInput.files[0];
        if (!file) {
            setStatus('idle', '等待选择文件');
            return;
        }
        if (!/\.(xlsx|xls)$/i.test(file.name)) {
            fileNameEl.textContent = '尚未选择文件';
            setStatus('error', '仅支持 .xlsx / .xls 格式的文件');
            return;
        }
        fileNameEl.textContent = file.name;
        upload(file);
    });
})();
