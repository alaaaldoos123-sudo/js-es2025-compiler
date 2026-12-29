package compiler;

import ast.ASTNode;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class ASTVisualizer {

    public Path generateHtml(
            ASTNode astRoot,
            String sourceLabel,
            ASTStats.StatsReport stats,
            Path outputPath
    ) throws IOException {
        Path parent = outputPath.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        String treeJson = new ASTJsonExporter(true).export(astRoot);
        String estreeJson = new ASTJsonExporter(false).export(astRoot);

        String safeTreeJson = escapeForScriptTag(treeJson);
        String safeEstreeJson = escapeForScriptTag(estreeJson);
        String safeTitle = escapeHtml(sourceLabel);

        String statsBadges = "";
        if (stats != null) {
            statsBadges = String.format(
                    Locale.ROOT,
                    "<span class=\"pill\">Parse Tree: <b>%d</b> nodes (depth %d)</span>"
                            + "<span class=\"pill\">AST: <b>%d</b> nodes (depth %d)</span>"
                            + "<span class=\"pill accent\">Reduction: <b>%.1f%%</b></span>",
                    stats.parseTreeTotalWithEof(),
                    stats.parseTreeMaxDepth(),
                    stats.astTotalNodes(),
                    stats.astMaxDepth(),
                    stats.reductionPercent()
            );
        }

        String html = buildHtmlDocument(safeTitle, statsBadges, safeTreeJson, safeEstreeJson);
        Files.writeString(outputPath, html, StandardCharsets.UTF_8);
        return outputPath;
    }

    public static Path defaultOutputPath(Path inputFile) {
        String fileName = inputFile.getFileName().toString();
        int dot = fileName.lastIndexOf('.');
        String baseName = dot > 0 ? fileName.substring(0, dot) : fileName;
        return Path.of("out", baseName + ".ast.html");
    }

    private static String escapeForScriptTag(String json) {
        return json.replace("</", "<\\/").replace("<!--", "<\\!--");
    }

    private static String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String buildHtmlDocument(
            String safeTitle,
            String statsBadges,
            String safeTreeJson,
            String safeEstreeJson
    ) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1.0">
                  <title>AST Explorer — __TITLE__</title>
                  <style>
                    :root {
                      --bg: #f8fafc;
                      --panel: #ffffff;
                      --border: #cbd5e1;
                      --text: #0f172a;
                      --muted: #475569;
                      --primary: #1e3a5f;
                      --cat-program-bg: #1e3a5f; --cat-program-fg: #ffffff; --cat-program-bd: #1e3a5f;
                      --cat-decl-bg: #dbeafe; --cat-decl-fg: #1e40af; --cat-decl-bd: #93c5fd;
                      --cat-stmt-bg: #e0e7ff; --cat-stmt-fg: #3730a3; --cat-stmt-bd: #a5b4fc;
                      --cat-expr-bg: #f3e8ff; --cat-expr-fg: #6b21a8; --cat-expr-bd: #d8b4fe;
                      --cat-pattern-bg: #fef3c7; --cat-pattern-fg: #92400e; --cat-pattern-bd: #fcd34d;
                      --cat-module-bg: #cffafe; --cat-module-fg: #155e75; --cat-module-bd: #67e8f9;
                      --cat-leaf-bg: #dcfce7; --cat-leaf-fg: #166534; --cat-leaf-bd: #86efac;
                    }
                    * { box-sizing: border-box; }
                    body {
                      margin: 0;
                      font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
                      background: var(--bg);
                      color: var(--text);
                      height: 100vh;
                      display: flex;
                      flex-direction: column;
                      overflow: hidden;
                    }
                    header {
                      background: var(--primary);
                      color: #ffffff;
                      padding: 10px 16px;
                      display: flex;
                      align-items: center;
                      justify-content: space-between;
                      gap: 12px;
                      flex-wrap: wrap;
                    }
                    header h1 {
                      margin: 0;
                      font-size: 15px;
                      font-weight: 700;
                      letter-spacing: 0.2px;
                    }
                    .file-name {
                      font-family: Consolas, monospace;
                      font-size: 13px;
                      background: rgba(255,255,255,0.16);
                      padding: 2px 8px;
                      border-radius: 4px;
                      margin-left: 8px;
                    }
                    .stats-bar { display: flex; gap: 8px; flex-wrap: wrap; }
                    .pill {
                      font-size: 12px;
                      background: rgba(255,255,255,0.14);
                      padding: 3px 9px;
                      border-radius: 999px;
                    }
                    .pill.accent { background: #0f766e; }
                    .toolbar {
                      background: var(--panel);
                      border-bottom: 1px solid var(--border);
                      padding: 8px 14px;
                      display: flex;
                      align-items: center;
                      gap: 8px;
                      flex-wrap: wrap;
                    }
                    .toolbar input[type="search"] {
                      padding: 6px 10px;
                      border: 1px solid var(--border);
                      border-radius: 5px;
                      min-width: 240px;
                      font-size: 13px;
                    }
                    .btn {
                      padding: 5px 10px;
                      border: 1px solid var(--border);
                      background: #ffffff;
                      color: var(--text);
                      border-radius: 5px;
                      font-size: 12.5px;
                      cursor: pointer;
                      font-weight: 600;
                    }
                    .btn:hover { background: #f1f5f9; }
                    .btn.primary { background: var(--primary); color: #ffffff; border-color: var(--primary); }
                    .btn.primary:hover { background: #162d4a; }
                    .spacer { flex: 1; }
                    .match-info { font-size: 12px; color: var(--muted); }
                    .legend {
                      background: #f1f5f9;
                      border-bottom: 1px solid var(--border);
                      padding: 5px 14px;
                      display: flex;
                      gap: 10px;
                      flex-wrap: wrap;
                      font-size: 11.5px;
                      align-items: center;
                    }
                    .badge {
                      display: inline-block;
                      padding: 2px 7px;
                      border-radius: 4px;
                      font-weight: 600;
                      font-size: 11px;
                      border: 1px solid transparent;
                      font-family: Consolas, monospace;
                    }
                    .cat-Program { background: var(--cat-program-bg); color: var(--cat-program-fg); border-color: var(--cat-program-bd); }
                    .cat-Declaration { background: var(--cat-decl-bg); color: var(--cat-decl-fg); border-color: var(--cat-decl-bd); }
                    .cat-Statement { background: var(--cat-stmt-bg); color: var(--cat-stmt-fg); border-color: var(--cat-stmt-bd); }
                    .cat-Expression { background: var(--cat-expr-bg); color: var(--cat-expr-fg); border-color: var(--cat-expr-bd); }
                    .cat-Pattern { background: var(--cat-pattern-bg); color: var(--cat-pattern-fg); border-color: var(--cat-pattern-bd); }
                    .cat-Module { background: var(--cat-module-bg); color: var(--cat-module-fg); border-color: var(--cat-module-bd); }
                    .cat-Leaf { background: var(--cat-leaf-bg); color: var(--cat-leaf-fg); border-color: var(--cat-leaf-bd); }

                    .workspace {
                      flex: 1;
                      display: grid;
                      grid-template-columns: 1fr 330px;
                      min-height: 0;
                    }
                    .tree-pane {
                      overflow: auto;
                      padding: 14px 18px;
                      background: var(--bg);
                    }
                    #treeCanvas {
                      transform-origin: top left;
                      transition: transform 0.1s ease-out;
                    }
                    .inspector {
                      background: var(--panel);
                      border-left: 1px solid var(--border);
                      padding: 14px;
                      overflow: auto;
                    }
                    .inspector h2 {
                      margin: 0 0 10px 0;
                      font-size: 13.5px;
                      color: var(--primary);
                      border-bottom: 1px solid var(--border);
                      padding-bottom: 6px;
                    }
                    .kv {
                      width: 100%;
                      border-collapse: collapse;
                      font-size: 12.5px;
                      margin-bottom: 12px;
                    }
                    .kv th, .kv td {
                      text-align: left;
                      padding: 5px 6px;
                      border-bottom: 1px solid #e2e8f0;
                      vertical-align: top;
                      word-break: break-word;
                    }
                    .kv th { color: var(--muted); width: 38%; font-weight: 600; }
                    .kv td { font-family: Consolas, monospace; color: var(--text); }

                    .node-wrap {
                      margin: 2px 0;
                    }
                    .node-row {
                      display: inline-flex;
                      align-items: center;
                      gap: 6px;
                      padding: 3px 8px;
                      border-radius: 5px;
                      cursor: pointer;
                      border: 1px solid transparent;
                      font-family: Consolas, monospace;
                      font-size: 13px;
                    }
                    .node-row:hover { background: #e2e8f0; }
                    .node-row.selected { background: #dbeafe; border-color: #2563eb; }
                    .node-row.match { background: #fef08a; border-color: #ca8a04; }
                    .toggle {
                      display: inline-block;
                      width: 16px;
                      text-align: center;
                      color: var(--muted);
                      user-select: none;
                      font-size: 11px;
                    }
                    .field-label { color: #64748b; font-size: 12px; }
                    .summary-val { color: #0f172a; font-weight: 600; }
                    .loc-tag { color: #94a3b8; font-size: 11px; }
                    .children {
                      margin-left: 20px;
                      padding-left: 10px;
                      border-left: 1px dashed #cbd5e1;
                    }
                    .children.collapsed { display: none; }
                    .null-val { color: #94a3b8; font-style: italic; font-family: Consolas, monospace; font-size: 12.5px; }

                    .json-modal {
                      position: fixed;
                      inset: 0;
                      background: rgba(15,23,42,0.55);
                      display: none;
                      align-items: center;
                      justify-content: center;
                      z-index: 50;
                    }
                    .json-modal.open { display: flex; }
                    .json-box {
                      background: #ffffff;
                      width: min(860px, 92vw);
                      height: min(82vh, 720px);
                      border-radius: 8px;
                      display: flex;
                      flex-direction: column;
                      overflow: hidden;
                      box-shadow: 0 20px 45px rgba(0,0,0,0.25);
                    }
                    .json-head {
                      padding: 10px 14px;
                      background: var(--primary);
                      color: #ffffff;
                      display: flex;
                      align-items: center;
                      justify-content: space-between;
                      gap: 8px;
                    }
                    .json-head h3 { margin: 0; font-size: 14px; }
                    .json-pre {
                      flex: 1;
                      margin: 0;
                      padding: 14px;
                      overflow: auto;
                      font-family: Consolas, monospace;
                      font-size: 12.5px;
                      background: #0f172a;
                      color: #e2e8f0;
                      line-height: 1.45;
                    }
                    @media (max-width: 820px) {
                      .workspace { grid-template-columns: 1fr; grid-template-rows: 1fr 240px; }
                      .inspector { border-left: none; border-top: 1px solid var(--border); }
                    }
                  </style>
                </head>
                <body>
                  <header>
                    <div>
                      <h1>ESTree AST Explorer <span class="file-name">__TITLE__</span></h1>
                    </div>
                    <div class="stats-bar">__STATS__</div>
                  </header>

                  <div class="toolbar">
                    <input type="search" id="searchInput" placeholder="Search node type, identifier, operator, literal...">
                    <span class="match-info" id="matchInfo"></span>
                    <button class="btn" id="expandAllBtn">Expand All</button>
                    <button class="btn" id="collapseAllBtn">Collapse All</button>
                    <button class="btn" id="zoomOutBtn">Zoom -</button>
                    <button class="btn" id="zoomResetBtn">100%</button>
                    <button class="btn" id="zoomInBtn">Zoom +</button>
                    <div class="spacer"></div>
                    <button class="btn primary" id="showJsonBtn">ESTree JSON</button>
                  </div>

                  <div class="legend">
                    <span><b>Categories:</b></span>
                    <span class="badge cat-Program">Program</span>
                    <span class="badge cat-Declaration">Declaration</span>
                    <span class="badge cat-Statement">Statement</span>
                    <span class="badge cat-Expression">Expression</span>
                    <span class="badge cat-Pattern">Pattern</span>
                    <span class="badge cat-Module">Module</span>
                    <span class="badge cat-Leaf">Leaf</span>
                  </div>

                  <div class="workspace">
                    <div class="tree-pane">
                      <div id="treeCanvas"></div>
                    </div>
                    <aside class="inspector">
                      <h2>Node Inspector</h2>
                      <div id="inspectorBody">
                        <p style="color:#64748b;font-size:12.5px;">Click or hover any AST node to inspect its type, source location, and ESTree fields.</p>
                      </div>
                    </aside>
                  </div>

                  <div class="json-modal" id="jsonModal">
                    <div class="json-box">
                      <div class="json-head">
                        <h3>Standard ESTree JSON</h3>
                        <div>
                          <button class="btn" id="copyJsonBtn">Copy JSON</button>
                          <button class="btn" id="closeJsonBtn">Close</button>
                        </div>
                      </div>
                      <pre class="json-pre" id="jsonPre"></pre>
                    </div>
                  </div>

                  <script>
                    const TREE_DATA = __TREE_JSON__;
                    const RAW_ESTREE_JSON = __ESTREE_JSON__;

                    const META_KEYS = new Set(["type", "category", "loc"]);
                    let zoomLevel = 1.0;
                    let selectedRow = null;
                    const allNodeRecords = [];

                    function isAstNode(v) {
                      return v && typeof v === "object" && !Array.isArray(v) && typeof v.type === "string";
                    }

                    function nodeSummary(node) {
                      if (node.name !== undefined) return "[" + node.name + "]";
                      if (node.raw !== undefined) return "[" + node.raw + "]";
                      if (node.operator !== undefined) {
                        const suffix = node.prefix === false ? ", postfix" : "";
                        return "[" + node.operator + suffix + "]";
                      }
                      if (node.kind !== undefined) return "[" + node.kind + "]";
                      if (node.type === "TemplateElement" && node.value) {
                        return "[" + JSON.stringify(node.value.raw) + (node.tail ? ", tail" : "") + "]";
                      }
                      const flags = [];
                      if (node.async) flags.push("async");
                      if (node.generator) flags.push("generator");
                      if (node.static) flags.push("static");
                      if (node.optional) flags.push("optional");
                      if (node.delegate) flags.push("delegate");
                      return flags.length ? "[" + flags.join(", ") + "]" : "";
                    }

                    function getChildFields(node) {
                      const children = [];
                      const primitives = [];
                      for (const [k, v] of Object.entries(node)) {
                        if (META_KEYS.has(k)) continue;
                        if (isAstNode(v)) {
                          children.push({ key: k, kind: "node", value: v });
                        } else if (Array.isArray(v)) {
                          children.push({ key: k, kind: "list", value: v });
                        } else if (v === null) {
                          primitives.push([k, "null"]);
                        } else if (typeof v === "object") {
                          primitives.push([k, JSON.stringify(v)]);
                        } else {
                          primitives.push([k, String(v)]);
                        }
                      }
                      return { children, primitives };
                    }

                    function renderInspector(node) {
                      const { children, primitives } = getChildFields(node);
                      const locText = node.loc ? ("Line " + node.loc.line + ", Col " + node.loc.column) : "N/A";
                      let html = '<table class="kv">';
                      html += '<tr><th>type</th><td><span class="badge cat-' + node.category + '">' + escapeHtml(node.type) + '</span></td></tr>';
                      html += '<tr><th>category</th><td>' + escapeHtml(node.category || "Node") + '</td></tr>';
                      html += '<tr><th>location</th><td>' + escapeHtml(locText) + '</td></tr>';
                      for (const [k, v] of primitives) {
                        html += '<tr><th>' + escapeHtml(k) + '</th><td>' + escapeHtml(v) + '</td></tr>';
                      }
                      for (const c of children) {
                        const desc = c.kind === "list"
                          ? ("Array(" + c.value.length + ")")
                          : (c.value ? c.value.type : "null");
                        html += '<tr><th>' + escapeHtml(c.key) + '</th><td>' + escapeHtml(desc) + '</td></tr>';
                      }
                      html += '</table>';
                      document.getElementById("inspectorBody").innerHTML = html;
                    }

                    function escapeHtml(str) {
                      return String(str)
                        .replace(/&/g, "&amp;")
                        .replace(/</g, "&lt;")
                        .replace(/>/g, "&gt;")
                        .replace(/"/g, "&quot;");
                    }

                    function buildNodeElement(node, fieldLabel) {
                      const wrap = document.createElement("div");
                      wrap.className = "node-wrap";

                      const { children, primitives } = getChildFields(node);
                      const hasExpandable = children.some(c => c.kind === "node" || (c.kind === "list" && c.value.length > 0));

                      const row = document.createElement("div");
                      row.className = "node-row";

                      const toggle = document.createElement("span");
                      toggle.className = "toggle";
                      toggle.textContent = hasExpandable ? "▾" : "•";
                      row.appendChild(toggle);

                      if (fieldLabel) {
                        const fl = document.createElement("span");
                        fl.className = "field-label";
                        fl.textContent = fieldLabel + ":";
                        row.appendChild(fl);
                      }

                      const badge = document.createElement("span");
                      badge.className = "badge cat-" + (node.category || "Expression");
                      badge.textContent = node.type;
                      row.appendChild(badge);

                      const summary = nodeSummary(node);
                      if (summary) {
                        const sv = document.createElement("span");
                        sv.className = "summary-val";
                        sv.textContent = summary;
                        row.appendChild(sv);
                      }

                      if (node.loc && node.loc.line > 0) {
                        const lt = document.createElement("span");
                        lt.className = "loc-tag";
                        lt.textContent = "@" + node.loc.line + ":" + node.loc.column;
                        row.appendChild(lt);
                      }

                      wrap.appendChild(row);

                      let childrenDiv = null;
                      if (hasExpandable) {
                        childrenDiv = document.createElement("div");
                        childrenDiv.className = "children";

                        for (const c of children) {
                          if (c.kind === "node") {
                            childrenDiv.appendChild(buildNodeElement(c.value, c.key));
                          } else if (c.kind === "list" && c.value.length > 0) {
                            const listHeader = document.createElement("div");
                            listHeader.className = "node-wrap";
                            const lr = document.createElement("div");
                            lr.className = "node-row";
                            const ltog = document.createElement("span");
                            ltog.className = "toggle";
                            ltog.textContent = "▾";
                            const lf = document.createElement("span");
                            lf.className = "field-label";
                            lf.textContent = c.key + " [" + c.value.length + "]";
                            lr.appendChild(ltog);
                            lr.appendChild(lf);
                            listHeader.appendChild(lr);

                            const listItems = document.createElement("div");
                            listItems.className = "children";
                            c.value.forEach((item, idx) => {
                              if (item === null) {
                                const hole = document.createElement("div");
                                hole.className = "null-val";
                                hole.textContent = "[" + idx + "]: null (hole)";
                                listItems.appendChild(hole);
                              } else if (isAstNode(item)) {
                                listItems.appendChild(buildNodeElement(item, "[" + idx + "]"));
                              }
                            });
                            listHeader.appendChild(listItems);

                            lr.addEventListener("click", (e) => {
                              e.stopPropagation();
                              const collapsed = listItems.classList.toggle("collapsed");
                              ltog.textContent = collapsed ? "▸" : "▾";
                            });
                            childrenDiv.appendChild(listHeader);
                          }
                        }
                        wrap.appendChild(childrenDiv);
                      }

                      row.addEventListener("mouseenter", () => {
                        if (!selectedRow) renderInspector(node);
                      });

                      row.addEventListener("click", (e) => {
                        e.stopPropagation();
                        if (selectedRow) selectedRow.classList.remove("selected");
                        selectedRow = row;
                        row.classList.add("selected");
                        renderInspector(node);
                        if (childrenDiv && e.target === toggle) {
                          const collapsed = childrenDiv.classList.toggle("collapsed");
                          toggle.textContent = collapsed ? "▸" : "▾";
                        }
                      });

                      row.addEventListener("dblclick", (e) => {
                        e.stopPropagation();
                        if (childrenDiv) {
                          const collapsed = childrenDiv.classList.toggle("collapsed");
                          toggle.textContent = collapsed ? "▸" : "▾";
                        }
                      });

                      const searchText = (node.type + " " + summary + " " + primitives.map(p => p[1]).join(" ")).toLowerCase();
                      allNodeRecords.push({ row, wrap, searchText });
                      return wrap;
                    }

                    const canvas = document.getElementById("treeCanvas");
                    canvas.appendChild(buildNodeElement(TREE_DATA, null));
                    renderInspector(TREE_DATA);

                    function setAllCollapsed(collapsed) {
                      document.querySelectorAll(".children").forEach(el => {
                        el.classList.toggle("collapsed", collapsed);
                      });
                      document.querySelectorAll(".toggle").forEach(el => {
                        if (el.textContent !== "•") {
                          el.textContent = collapsed ? "▸" : "▾";
                        }
                      });
                    }

                    document.getElementById("expandAllBtn").addEventListener("click", () => setAllCollapsed(false));
                    document.getElementById("collapseAllBtn").addEventListener("click", () => setAllCollapsed(true));

                    function applyZoom() {
                      canvas.style.transform = "scale(" + zoomLevel.toFixed(2) + ")";
                      document.getElementById("zoomResetBtn").textContent = Math.round(zoomLevel * 100) + "%";
                    }
                    document.getElementById("zoomInBtn").addEventListener("click", () => { zoomLevel = Math.min(1.8, zoomLevel + 0.1); applyZoom(); });
                    document.getElementById("zoomOutBtn").addEventListener("click", () => { zoomLevel = Math.max(0.5, zoomLevel - 0.1); applyZoom(); });
                    document.getElementById("zoomResetBtn").addEventListener("click", () => { zoomLevel = 1.0; applyZoom(); });

                    const searchInput = document.getElementById("searchInput");
                    const matchInfo = document.getElementById("matchInfo");
                    searchInput.addEventListener("input", () => {
                      const q = searchInput.value.trim().toLowerCase();
                      let hits = 0;
                      for (const rec of allNodeRecords) {
                        const matched = q.length > 0 && rec.searchText.includes(q);
                        rec.row.classList.toggle("match", matched);
                        if (matched) {
                          hits++;
                          let p = rec.wrap.parentElement;
                          while (p && p !== canvas) {
                            if (p.classList.contains("children") && p.classList.contains("collapsed")) {
                              p.classList.remove("collapsed");
                              const prevRow = p.previousElementSibling;
                              if (prevRow) {
                                const t = prevRow.querySelector(".toggle");
                                if (t) t.textContent = "▾";
                              }
                            }
                            p = p.parentElement;
                          }
                        }
                      }
                      matchInfo.textContent = q.length > 0 ? (hits + " match(es)") : "";
                    });

                    const jsonText = JSON.stringify(RAW_ESTREE_JSON, null, 2);
                    const modal = document.getElementById("jsonModal");
                    document.getElementById("jsonPre").textContent = jsonText;
                    document.getElementById("showJsonBtn").addEventListener("click", () => modal.classList.add("open"));
                    document.getElementById("closeJsonBtn").addEventListener("click", () => modal.classList.remove("open"));
                    modal.addEventListener("click", (e) => { if (e.target === modal) modal.classList.remove("open"); });
                    document.getElementById("copyJsonBtn").addEventListener("click", () => {
                      const btn = document.getElementById("copyJsonBtn");
                      const done = () => { btn.textContent = "Copied!"; setTimeout(() => btn.textContent = "Copy JSON", 1400); };
                      if (navigator.clipboard && navigator.clipboard.writeText) {
                        navigator.clipboard.writeText(jsonText).then(done).catch(() => fallbackCopy(jsonText, done));
                      } else {
                        fallbackCopy(jsonText, done);
                      }
                    });
                    function fallbackCopy(text, onDone) {
                      const ta = document.createElement("textarea");
                      ta.value = text;
                      document.body.appendChild(ta);
                      ta.select();
                      try { document.execCommand("copy"); } catch (e) {}
                      document.body.removeChild(ta);
                      onDone();
                    }
                  </script>
                </body>
                </html>
                """.replace("__TITLE__", safeTitle)
                .replace("__STATS__", statsBadges)
                .replace("__TREE_JSON__", safeTreeJson)
                .replace("__ESTREE_JSON__", safeEstreeJson);
    }
}
