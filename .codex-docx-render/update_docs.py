from __future__ import annotations

from copy import deepcopy
from datetime import datetime
from pathlib import Path
import shutil

from docx import Document
from docx.oxml.ns import qn
from docx.shared import Pt


BASE = Path("C:/Users/32252/OneDrive/桌面/智能电商评价分析与回复系统")
INFO_PATH = BASE / "信息采集表-.docx"
MANUAL_PATH = BASE / "智能电商评价分析与回复系统 V1.0-说明书.docx"


def latest_backup(path: Path) -> Path:
    backups = sorted(path.parent.glob(f"{path.stem}.backup-*{path.suffix}"))
    if not backups:
        raise FileNotFoundError(f"backup not found for {path}")
    return backups[-1]


def restore_latest_backups() -> None:
    for path in (INFO_PATH, MANUAL_PATH):
        shutil.copy2(latest_backup(path), path)


def make_backup() -> None:
    stamp = datetime.now().strftime("%Y%m%d-%H%M%S")
    for path in (INFO_PATH, MANUAL_PATH):
        backup = path.with_name(path.stem + f".backup-finalbase-{stamp}" + path.suffix)
        shutil.copy2(path, backup)


def set_run_font(run, size_pt: float | None = None, bold: bool | None = None) -> None:
    run.font.name = "Times New Roman"
    rpr = run._element.get_or_add_rPr()
    rpr.rFonts.set(qn("w:eastAsia"), "宋体")
    rpr.rFonts.set(qn("w:ascii"), "Times New Roman")
    rpr.rFonts.set(qn("w:hAnsi"), "Times New Roman")
    if size_pt is not None:
        run.font.size = Pt(size_pt)
    if bold is not None:
        run.bold = bold


def replace_cell_text(cell, text: str, size_pt: float | None = None) -> None:
    first = cell.paragraphs[0]
    template_run = first.runs[0] if first.runs else None
    ppr = deepcopy(first._p.pPr) if first._p.pPr is not None else None
    rpr = deepcopy(template_run._r.rPr) if template_run is not None and template_run._r.rPr is not None else None

    for child in list(cell._tc):
        if child.tag.endswith("}p"):
            cell._tc.remove(child)

    p = cell.add_paragraph()
    if ppr is not None:
        p._p.insert(0, ppr)
    run = p.add_run(text)
    if rpr is not None:
        run._r.insert(0, rpr)
    set_run_font(run, size_pt=size_pt)


def update_info_doc() -> None:
    doc = Document(INFO_PATH)
    table = doc.tables[0]
    replace_cell_text(table.rows[18].cells[4], "Java、JavaScript、Vue、SQL、HTML/CSS")
    replace_cell_text(table.rows[18].cells[9], "4016 行")
    replace_cell_text(table.rows[19].cells[4], "提升电商差评识别、风险评估、客服回复和数据复盘效率。")
    replace_cell_text(table.rows[20].cells[4], "电商客服、售后运营、用户评价管理。")
    replace_cell_text(
        table.rows[21].cells[4],
        "本软件支持账号登录注册、差评录入、AI情绪分析、分类识别、风险分级、辱骂检测、挽回概率预测、三风格回复生成、补偿建议、模板收藏、历史记录、数据统计和后台管理。",
    )
    replace_cell_text(
        table.rows[22].cells[4],
        "Vue3、Element Plus、ECharts构建前端；Spring Boot、MyBatis-Plus、JWT、MySQL提供后端；接入DeepSeek/OpenAI兼容API，支持本地规则兜底。",
    )
    replace_cell_text(table.rows[23].cells[4], "【人工智能软件】、【大数据软件】")
    doc.save(INFO_PATH)


def add_manual_paragraph(doc, style: str, text: str) -> None:
    p = doc.add_paragraph(style=style)
    run = p.add_run(text)
    set_run_font(run)


def update_manual_doc() -> None:
    doc = Document(MANUAL_PATH)
    for p in list(doc.paragraphs)[19:]:
        p._element.getparent().remove(p._element)

    body = [
        ("h1", "一、系统简介"),
        ("p", "智能电商评价分析与回复系统是面向淘宝、京东、拼多多等电商经营场景的客服辅助工具，核心功能包含账号登录注册、差评提交、AI情绪分析、风险等级判断、辱骂检测、挽回概率预测、三风格客服回复生成、补偿建议推荐、回复模板收藏、历史记录管理、数据分析和管理员后台等模块，实现从差评录入到回复生成、处理跟踪和运营复盘的全流程数字化管理。"),
        ("h1", "二、登录与注册"),
        ("p", "本板块为智能电商评价分析与回复系统的入口模块，包含账号登录、账号注册和退出登录功能，为普通商家用户和管理员提供安全、便捷的系统访问方式。系统通过JWT令牌维护登录状态，并根据账号角色控制普通功能页面与管理员后台页面的访问权限。"),
        ("h2", "2.1 账号登录功能"),
        ("p_img", "用户进入系统登录页面后，输入用户名和密码并点击“登录”按钮。系统验证账号、密码和启用状态，验证通过后进入首页仪表盘；若账号不存在、密码错误或账号被禁用，页面会给出错误提示并拒绝访问。如图所示："),
        ("h2", "2.2 账号注册功能"),
        ("p_img", "新用户可在登录页切换到注册状态，填写用户名、昵称和不少于6位的登录密码。系统完成必填项校验和用户名唯一性检查后创建普通用户账号，注册成功后自动保存登录状态并进入首页仪表盘。如图所示："),
        ("h2", "2.3 退出登录功能"),
        ("p", "用户在系统右上角账号菜单中点击“退出登录”后，系统会清除本地JWT令牌和用户信息，并跳转回登录页面，防止他人继续使用当前账号访问差评数据、回复模板或后台管理数据。"),
        ("h1", "三、首页仪表盘"),
        ("p_img", "登录成功后，普通用户默认进入首页仪表盘。页面展示差评总数、高风险差评、平均挽回概率、已挽回数量等关键指标，并通过差评分类图和近7天挽回趋势图辅助商家快速掌握近期差评处理情况。如图所示："),
        ("h2", "3.1 查看核心指标"),
        ("p", "仪表盘顶部以卡片形式展示当前账号下的差评总数、高风险差评数量、平均挽回概率和已挽回数量。用户可通过这些指标快速判断店铺差评规模、风险集中程度和客服处理效果。"),
        ("h2", "3.2 查看分类与趋势图表"),
        ("p", "页面下方使用ECharts展示差评分类占比和近7天挽回趋势。分类图用于识别物流、商品质量、客服服务、售后、价格等主要问题来源；趋势图用于观察不同日期的挽回概率变化，辅助运营复盘。"),
        ("h1", "四、差评分析"),
        ("p", "差评分析是系统的核心业务模块，用于将用户差评内容转换为结构化风险信息和客服处理建议。用户提交平台、商品名称、订单号和差评内容后，系统会完成AI分析、风险分级、关键词提取和回复生成。"),
        ("h2", "4.1 提交差评信息"),
        ("p_img", "用户进入“差评分析”页面，在表单中选择电商平台，填写商品名称、可选订单号和差评内容。系统支持淘宝、京东、拼多多和其他平台分类，差评内容最长支持1200字，用户可点击“填入示例”快速生成演示数据。如图所示："),
        ("h2", "4.2 一键分析并生成回复"),
        ("p_img", "表单信息填写完成后，用户点击“一键分析并生成回复”按钮。系统先保存差评记录，再调用AI分析服务识别情绪、分类、严重等级、辱骂风险、关键词和挽回概率，同时生成官方客服、温柔道歉、幽默三种风格的回复。如图所示："),
        ("h2", "4.3 查看AI分析结果"),
        ("p", "分析结果区域展示用户情绪、问题分类、风险等级、辱骂风险标记、挽回概率、关键词和建议动作。风险等级包括LOW、MEDIUM、HIGH、CRITICAL，系统会根据等级和情绪为客服处理优先级提供参考。"),
        ("h2", "4.4 收藏回复模板"),
        ("p", "每条AI回复卡片均支持收藏操作。用户点击收藏后，系统将回复内容、回复风格和差评分类保存为模板，便于后续在相似售后场景中复用成熟话术，提高客服回复效率。"),
        ("h1", "五、AI回复生成"),
        ("p_img", "AI回复生成模块支持不绑定具体订单或商品的临时话术生成。用户输入差评内容后，点击“生成三风格回复”按钮，系统会先执行文本分析，再生成官方客服、温柔道歉和幽默风格三类回复，适合客服临时处理或话术打磨。如图所示："),
        ("h2", "5.1 输入差评内容"),
        ("p", "用户在文本框中粘贴客户差评内容。系统限制输入长度并在页面显示字数，避免过长文本影响回复质量。若用户未输入内容直接生成，页面会提示“请输入差评内容”。"),
        ("h2", "5.2 生成三风格回复"),
        ("p", "系统根据差评内容和分析结果生成三类回复：官方客服风格强调规范、明确和处理动作；温柔道歉风格强调共情、安抚和信任修复；幽默风格在保持克制的前提下缓和用户情绪。"),
        ("h2", "5.3 查看补偿建议"),
        ("p", "回复结果中包含回复正文、补偿建议、优惠券额度和生成依据。系统会结合风险等级推荐不同额度的补偿方案，例如中等风险推荐较低额度，高风险和严重风险推荐更积极的跟进方案。"),
        ("h1", "六、历史记录"),
        ("p_img", "历史记录页面用于管理当前账号已提交的差评数据。用户可以按关键词、平台、风险等级和处理状态筛选记录，并查看每条差评的商品、内容、分类、挽回概率和当前处理状态。如图所示："),
        ("h2", "6.1 查询差评记录"),
        ("p", "用户可在搜索框输入商品名称或差评关键词，也可选择平台、等级和状态进行组合筛选。点击“查询”按钮后，系统分页展示符合条件的差评记录，方便客服按风险或处理进度定位问题。"),
        ("h2", "6.2 更新处理状态"),
        ("p", "每条记录的状态列支持直接选择“待处理”“已回复”“已挽回”“关闭”。用户修改状态后，系统立即保存状态变更，用于后续统计已挽回数量和跟踪客服处理闭环。"),
        ("h2", "6.3 查看差评详情"),
        ("p_img", "用户点击记录右侧“详情”按钮后，系统打开差评详情抽屉，展示商品、差评内容、关键词和关联回复。用户可在详情中继续收藏优质回复模板，也可删除不需要保留的记录。如图所示："),
        ("h1", "七、数据分析"),
        ("p_img", "数据分析页面用于从分类、平台、关键词和趋势四个角度观察店铺差评来源。页面展示差评分类统计、平台分布、关键词云分析和满意度趋势，帮助商家发现高频问题并评估服务改进方向。如图所示："),
        ("h2", "7.1 差评分类统计"),
        ("p", "差评分类统计以饼图展示物流、商品质量、客服服务、售后、价格和其他问题占比。商家可据此判断差评主要集中在哪类经营环节，并安排对应人员优先处理。"),
        ("h2", "7.2 平台分布"),
        ("p", "平台分布以柱状图展示淘宝、京东、拼多多和其他平台的差评数量。该图表可帮助商家区分不同平台的服务风险，识别需要重点优化的平台渠道。"),
        ("h2", "7.3 关键词云与趋势"),
        ("p", "关键词云根据历史差评关键词出现次数生成，字号越大代表出现越频繁。满意度趋势以挽回概率和已挽回数量展示近期变化，帮助商家判断客服处理策略是否产生改善效果。"),
        ("h1", "八、收藏模板"),
        ("p_img", "收藏模板页面用于沉淀和复用高质量客服话术。用户可查询、新增、编辑、复制和删除模板，模板字段包括标题、内容、回复风格、分类和使用次数。如图所示："),
        ("h2", "8.1 查询与复制模板"),
        ("p", "用户可通过关键词搜索模板标题或内容。点击“复制”按钮后，系统将模板内容写入剪贴板并累计使用次数，便于客服在平台后台或聊天窗口中快速粘贴回复。"),
        ("h2", "8.2 新增与编辑模板"),
        ("p_img", "点击“新增模板”或“编辑”按钮后，系统弹出模板编辑框。用户可维护模板标题、风格、分类和内容，保存后模板进入列表供后续复用。如图所示："),
        ("h2", "8.3 删除模板"),
        ("p", "对于不再适用的话术，用户点击“删除”按钮后，系统弹出确认提示。用户确认后模板从当前账号下删除，避免客服误用过期或不合适的回复内容。"),
        ("h1", "九、管理后台"),
        ("p", "管理员账号登录后可访问管理后台，普通用户无法进入后台页面。后台包含平台总览、用户管理和差评审核模块，用于从系统整体角度查看运行情况、维护账号状态和监督差评处理记录。"),
        ("h2", "9.1 平台总览"),
        ("p_img", "平台总览页面展示系统用户数、差评总数、高风险差评数量、已挽回数量、分类统计、平台分布和趋势数据。管理员可通过该页面快速了解系统整体使用情况和风险变化。如图所示："),
        ("h2", "9.2 用户管理"),
        ("p_img", "用户管理页面按用户名、角色和状态分页查询账号信息。管理员可以查看用户昵称、角色、启用状态和创建时间，并对账号信息进行维护，保障系统访问权限可控。如图所示："),
        ("h2", "9.3 差评审核"),
        ("p_img", "差评审核页面用于查看全平台差评记录，支持按用户、平台、等级和状态筛选。管理员可检查差评内容、风险等级和处理状态，并根据实际情况调整记录状态。如图所示："),
        ("h1", "十、退出登录"),
        ("p", "用户完成差评分析、回复生成、模板维护或后台管理后，可通过页面右上角账号菜单退出系统。退出后系统清除登录凭证并返回登录页，再次访问业务页面时需要重新登录。"),
    ]

    style_map = {"h1": "Heading 6", "h2": "Heading 9", "p": "Normal", "p_img": "Normal"}
    for kind, text in body:
        add_manual_paragraph(doc, style_map[kind], text)
        if kind == "p_img":
            doc.add_paragraph(style="Normal")
    doc.save(MANUAL_PATH)


def main() -> None:
    restore_latest_backups()
    make_backup()
    update_info_doc()
    update_manual_doc()
    print(INFO_PATH)
    print(MANUAL_PATH)


if __name__ == "__main__":
    main()
