Add-Type -AssemblyName System.Drawing

$outDir = Join-Path $PSScriptRoot '..\data\files\local\web-mall\theme'
$outDir = [System.IO.Path]::GetFullPath($outDir)
if (!(Test-Path $outDir)) { New-Item -ItemType Directory -Path $outDir | Out-Null }

$code = @'
using System;
using System.Drawing;
using System.Drawing.Drawing2D;
using System.Drawing.Imaging;
using System.Drawing.Text;
using System.IO;

public static class NovaThemeGenerator
{
    static readonly string FontCN = "Microsoft YaHei UI";
    static readonly string FontEN = "Segoe UI";
    static readonly Color Red = Color.FromArgb(240, 68, 46);
    static readonly Color RedDeep = Color.FromArgb(200, 35, 26);
    static readonly Color Orange = Color.FromArgb(255, 138, 61);
    static readonly Color Yellow = Color.FromArgb(255, 200, 61);
    static readonly Color Mint = Color.FromArgb(40, 184, 165);
    static readonly Color Sky = Color.FromArgb(76, 154, 255);
    static readonly Color Violet = Color.FromArgb(139, 108, 255);
    static readonly Color Rose = Color.FromArgb(255, 92, 122);
    static readonly Color Ink = Color.FromArgb(34, 37, 42);
    static readonly Color Cream = Color.FromArgb(255, 247, 241);

    public static void GenerateAll(string dir)
    {
        GenerateLogo(Path.Combine(dir, "nova-logo.png"), 400, 200, 74);
        GenerateLogo(Path.Combine(dir, "nova-logo-small.png"), 254, 90, 42);
        GenerateMenuIcons(dir);
        GenerateTabIcons(dir);
        GenerateMemberIcons(dir);
        string productDir = Path.Combine(dir, "..", "product");
        Directory.CreateDirectory(productDir);
        GenerateProducts(productDir);
        GenerateBanners(dir);
        GenerateHotspot(dir);
        GeneratePromoHeaders(dir);
        GeneratePageBackground(dir);
        GenerateSplash(dir);
    }

    static Bitmap Canvas(int w, int h, Color bg)
    {
        Bitmap bmp = new Bitmap(w, h, PixelFormat.Format32bppArgb);
        using (Graphics g = Graphics.FromImage(bmp))
        {
            g.Clear(bg);
        }
        return bmp;
    }

    static Graphics Prepare(Bitmap bmp)
    {
        Graphics g = Graphics.FromImage(bmp);
        g.SmoothingMode = SmoothingMode.AntiAlias;
        g.InterpolationMode = InterpolationMode.HighQualityBicubic;
        g.PixelOffsetMode = PixelOffsetMode.HighQuality;
        g.TextRenderingHint = TextRenderingHint.AntiAliasGridFit;
        return g;
    }

    static Color A(Color c, int alpha)
    {
        return Color.FromArgb(alpha, c.R, c.G, c.B);
    }

    static GraphicsPath RoundRect(float x, float y, float w, float h, float r)
    {
        r = Math.Min(r, Math.Min(w, h) / 2f);
        GraphicsPath p = new GraphicsPath();
        p.AddArc(x, y, r * 2, r * 2, 180, 90);
        p.AddArc(x + w - r * 2, y, r * 2, r * 2, 270, 90);
        p.AddArc(x + w - r * 2, y + h - r * 2, r * 2, r * 2, 0, 90);
        p.AddArc(x, y + h - r * 2, r * 2, r * 2, 90, 90);
        p.CloseFigure();
        return p;
    }

    static LinearGradientBrush Grad(float x, float y, float w, float h, Color c1, Color c2, float angle)
    {
        return new LinearGradientBrush(new RectangleF(x, y, w, h), c1, c2, angle);
    }

    static void FillRound(Graphics g, float x, float y, float w, float h, float r, Color c)
    {
        using (GraphicsPath p = RoundRect(x, y, w, h, r))
        using (SolidBrush b = new SolidBrush(c)) g.FillPath(b, p);
    }

    static void FillRoundGrad(Graphics g, float x, float y, float w, float h, float r, Color c1, Color c2, float angle)
    {
        using (GraphicsPath p = RoundRect(x, y, w, h, r))
        using (LinearGradientBrush b = Grad(x, y, w, h, c1, c2, angle)) g.FillPath(b, p);
    }

    static void StrokeRound(Graphics g, float x, float y, float w, float h, float r, Color c, float width)
    {
        using (GraphicsPath p = RoundRect(x, y, w, h, r))
        using (Pen pen = new Pen(c, width)) { pen.LineJoin = LineJoin.Round; g.DrawPath(pen, p); }
    }

    static void FillCircle(Graphics g, float cx, float cy, float r, Color c)
    {
        using (SolidBrush b = new SolidBrush(c)) g.FillEllipse(b, cx - r, cy - r, r * 2, r * 2);
    }

    static void FillEllipseRect(Graphics g, float x, float y, float w, float h, Color c)
    {
        using (SolidBrush b = new SolidBrush(c)) g.FillEllipse(b, x, y, w, h);
    }

    static void StrokeEllipse(Graphics g, float x, float y, float w, float h, Color c, float width)
    {
        using (Pen pen = new Pen(c, width)) { pen.LineJoin = LineJoin.Round; g.DrawEllipse(pen, x, y, w, h); }
    }

    static void DrawText(Graphics g, string text, float size, FontStyle style, string family, Color color,
        float x, float y, float w, float h, StringAlignment hAlign, StringAlignment vAlign)
    {
        using (Font f = new Font(family, size, style, GraphicsUnit.Pixel))
        using (SolidBrush b = new SolidBrush(color))
        using (StringFormat sf = new StringFormat())
        {
            sf.Alignment = hAlign;
            sf.LineAlignment = vAlign;
            sf.Trimming = StringTrimming.EllipsisCharacter;
            sf.FormatFlags = StringFormatFlags.NoWrap;
            g.DrawString(text, f, b, new RectangleF(x, y, w, h), sf);
        }
    }

    static void DrawTextOutline(Graphics g, string text, float size, FontStyle style, string family, Color fill,
        Color outline, float x, float y, float w, float h, StringAlignment hAlign, StringAlignment vAlign)
    {
        using (Font f = new Font(family, size, style, GraphicsUnit.Pixel))
        using (StringFormat sf = new StringFormat())
        using (GraphicsPath p = new GraphicsPath())
        {
            sf.Alignment = hAlign;
            sf.LineAlignment = vAlign;
            sf.FormatFlags = StringFormatFlags.NoWrap;
            p.AddString(text, f.FontFamily, (int)style, size, new RectangleF(x, y, w, h), sf);
            using (SolidBrush b = new SolidBrush(fill)) g.FillPath(b, p);
            using (Pen pen = new Pen(outline, 2f)) g.DrawPath(pen, p);
        }
    }

    static void Sparkle(Graphics g, float cx, float cy, float r, Color c)
    {
        PointF[] pts = new PointF[] {
            new PointF(cx, cy - r), new PointF(cx + r * 0.28f, cy - r * 0.28f),
            new PointF(cx + r, cy), new PointF(cx + r * 0.28f, cy + r * 0.28f),
            new PointF(cx, cy + r), new PointF(cx - r * 0.28f, cy + r * 0.28f),
            new PointF(cx - r, cy), new PointF(cx - r * 0.28f, cy - r * 0.28f)
        };
        using (SolidBrush b = new SolidBrush(c)) g.FillPolygon(b, pts);
    }

    static void Star(Graphics g, float cx, float cy, float r, Color c)
    {
        PointF[] pts = new PointF[10];
        for (int i = 0; i < 10; i++)
        {
            double ang = -Math.PI / 2 + i * Math.PI / 5;
            float rr = (i % 2 == 0) ? r : r * 0.45f;
            pts[i] = new PointF(cx + (float)Math.Cos(ang) * rr, cy + (float)Math.Sin(ang) * rr);
        }
        using (SolidBrush b = new SolidBrush(c)) g.FillPolygon(b, pts);
    }

    static void BagIcon(Graphics g, float cx, float cy, float s, Color fill, Color accent)
    {
        // shopping bag glyph
        using (Pen pen = new Pen(fill, s * 0.16f)) { pen.StartCap = LineCap.Round; pen.EndCap = LineCap.Round; g.DrawArc(pen, cx - s * 0.24f, cy - s * 0.46f, s * 0.48f, s * 0.48f, 180, 180); }
        FillRoundGrad(g, cx - s * 0.42f, cy - s * 0.18f, s * 0.84f, s * 0.76f, s * 0.14f, fill, accent, 90f);
        using (SolidBrush b = new SolidBrush(Color.FromArgb(255, 255, 255, 235))) Star(g, cx, cy + s * 0.2f, s * 0.15f, Color.FromArgb(255, 255, 255));
    }

    static void GenerateLogo(string path, int w, int h, int fontSize)
    {
        using (Bitmap bmp = Canvas(w, h, Color.Transparent))
        {
            using (Graphics g = Prepare(bmp))
            {
                float mark = h * 0.56f;
                float mx = w * 0.045f;
                float my = (h - mark) / 2f;
                // original mark: rounded shopping bag / spark
                FillRound(g, mx, my, mark, mark, mark * 0.28f, Color.White);
                using (Pen pen = new Pen(Red, mark * 0.1f)) { pen.StartCap = LineCap.Round; pen.EndCap = LineCap.Round; g.DrawArc(pen, mx + mark * 0.26f, my + mark * 0.12f, mark * 0.48f, mark * 0.5f, 180, 180); }
                Star(g, mx + mark * 0.5f, my + mark * 0.58f, mark * 0.18f, Red);
                // word mark
                float tx = mx + mark + w * 0.035f;
                DrawText(g, "NOVA", fontSize, FontStyle.Bold, FontEN, Color.White, tx, -h * 0.02f, w - tx, h, StringAlignment.Near, StringAlignment.Center);
            }
            bmp.Save(path, ImageFormat.Png);
        }
    }

    static void GenerateMenuIcons(string dir)
    {
        MenuIcon(dir, "nova-menu-seckill.png", Color.FromArgb(255, 122, 69), Color.FromArgb(240, 68, 46), "flash");
        MenuIcon(dir, "nova-menu-group.png", Color.FromArgb(176, 108, 255), Color.FromArgb(255, 107, 154), "group");
        MenuIcon(dir, "nova-menu-category.png", Color.FromArgb(255, 159, 67), Color.FromArgb(255, 107, 61), "category");
        MenuIcon(dir, "nova-menu-points.png", Color.FromArgb(86, 180, 255), Color.FromArgb(61, 123, 255), "points");
        MenuIcon(dir, "nova-menu-history.png", Color.FromArgb(46, 211, 198), Color.FromArgb(43, 156, 232), "history");
        MenuIcon(dir, "nova-menu-bargain.png", Color.FromArgb(255, 107, 138), Color.FromArgb(226, 61, 104), "bargain");
        MenuIcon(dir, "nova-menu-coupon.png", Color.FromArgb(255, 200, 61), Color.FromArgb(255, 145, 77), "coupon");
        MenuIcon(dir, "nova-menu-article.png", Color.FromArgb(76, 208, 138), Color.FromArgb(34, 168, 122), "article");
        MenuIcon(dir, "nova-menu-order.png", Color.FromArgb(108, 140, 255), Color.FromArgb(74, 92, 232), "order");
        MenuIcon(dir, "nova-menu-sign.png", Color.FromArgb(255, 140, 90), Color.FromArgb(240, 78, 62), "sign");
    }

    static void MenuIcon(string dir, string file, Color c1, Color c2, string kind)
    {
        using (Bitmap bmp = Canvas(135, 135, Color.Transparent))
        {
            using (Graphics g = Prepare(bmp))
            {
                // soft shadow
                FillCircle(g, 68, 72, 58, Color.FromArgb(22, 0, 0, 0));
                using (GraphicsPath p = new GraphicsPath())
                using (LinearGradientBrush b = Grad(8, 8, 119, 119, c1, c2, 135f))
                {
                    p.AddEllipse(8, 8, 119, 119);
                    g.FillPath(b, p);
                }
                // top highlight
                using (GraphicsPath p = new GraphicsPath())
                using (SolidBrush b = new SolidBrush(Color.FromArgb(34, 255, 255, 255)))
                {
                    p.AddEllipse(17, 12, 82, 52);
                    g.FillPath(b, p);
                }
                DrawMenuGlyph(g, kind, 67.5f, 67.5f, c2);
            }
            bmp.Save(Path.Combine(dir, file), ImageFormat.Png);
        }
    }

    static void DrawMenuGlyph(Graphics g, string kind, float cx, float cy, Color accent)
    {
        Color w = Color.White;
        using (SolidBrush wb = new SolidBrush(w))
        using (Pen wp = new Pen(w, 6f))
        {
            wp.StartCap = LineCap.Round; wp.EndCap = LineCap.Round; wp.LineJoin = LineJoin.Round;
            if (kind == "flash")
            {
                PointF[] pts = new PointF[] {
                    new PointF(cx + 9, cy - 35), new PointF(cx - 20, cy + 4),
                    new PointF(cx - 2, cy + 4), new PointF(cx - 8, cy + 35),
                    new PointF(cx + 23, cy - 6), new PointF(cx + 3, cy - 6)
                };
                g.FillPolygon(wb, pts);
            }
            else if (kind == "group")
            {
                FillCircle(g, cx - 14, cy - 12, 12, w);
                FillRound(g, cx - 34, cy + 4, 40, 28, 13, w);
                FillCircle(g, cx + 18, cy - 4, 10, Color.FromArgb(235, 255, 255, 255));
                FillRound(g, cx + 2, cy + 10, 34, 24, 11, Color.FromArgb(235, 255, 255, 255));
            }
            else if (kind == "category")
            {
                FillRound(g, cx - 32, cy - 32, 25, 25, 7, w);
                FillRound(g, cx + 7, cy - 32, 25, 25, 7, w);
                FillRound(g, cx - 32, cy + 7, 25, 25, 7, w);
                FillRound(g, cx + 7, cy + 7, 25, 25, 7, Color.FromArgb(215, 255, 255, 255));
            }
            else if (kind == "points")
            {
                FillCircle(g, cx, cy, 31, w);
                using (Font f = new Font(FontEN, 34, FontStyle.Bold, GraphicsUnit.Pixel))
                using (SolidBrush b = new SolidBrush(accent))
                using (StringFormat sf = new StringFormat())
                {
                    sf.Alignment = StringAlignment.Center; sf.LineAlignment = StringAlignment.Center;
                    g.DrawString("¥", f, b, new RectangleF(cx - 32, cy - 33, 64, 64), sf);
                }
            }
            else if (kind == "history")
            {
                g.DrawEllipse(wp, cx - 28, cy - 28, 56, 56);
                g.DrawLine(wp, cx, cy - 16, cx, cy + 2);
                g.DrawLine(wp, cx, cy + 2, cx + 14, cy + 10);
                // arrow arc
                using (Pen p2 = new Pen(w, 5f)) { p2.StartCap = LineCap.Round; p2.EndCap = LineCap.Round; g.DrawArc(p2, cx - 34, cy - 34, 68, 68, 135, 85); }
                PointF[] ar = new PointF[] { new PointF(cx - 33, cy - 27), new PointF(cx - 23, cy - 34), new PointF(cx - 26, cy - 19) };
                g.FillPolygon(wb, ar);
            }
            else if (kind == "bargain")
            {
                GraphicsState state = g.Save();
                g.TranslateTransform(cx, cy);
                g.RotateTransform(-22);
                PointF[] pts = new PointF[] {
                    new PointF(-34, -22), new PointF(12, -22), new PointF(30, 0),
                    new PointF(12, 22), new PointF(-34, 22), new PointF(-24, 0)
                };
                g.FillPolygon(wb, pts);
                FillCircle(g, -19, 0, 5.5f, accent);
                g.Restore(state);
            }
            else if (kind == "coupon")
            {
                FillRound(g, cx - 34, cy - 21, 68, 42, 9, w);
                using (Pen dash = new Pen(accent, 4f)) { dash.DashPattern = new float[] { 2, 2 }; g.DrawLine(dash, cx + 13, cy - 15, cx + 13, cy + 15); }
                FillCircle(g, cx - 35, cy, 5, accent);
                FillCircle(g, cx + 35, cy, 5, accent);
                Star(g, cx - 12, cy, 12, accent);
            }
            else if (kind == "article")
            {
                FillRound(g, cx - 24, cy - 32, 48, 64, 8, w);
                using (Pen line = new Pen(accent, 5f)) { line.StartCap = LineCap.Round; line.EndCap = LineCap.Round; }
                using (Pen line = new Pen(accent, 5f))
                {
                    line.StartCap = LineCap.Round; line.EndCap = LineCap.Round;
                    g.DrawLine(line, cx - 13, cy - 15, cx + 13, cy - 15);
                    g.DrawLine(line, cx - 13, cy - 2, cx + 13, cy - 2);
                    g.DrawLine(line, cx - 13, cy + 11, cx + 5, cy + 11);
                }
            }
            else if (kind == "order")
            {
                FillRound(g, cx - 22, cy - 28, 44, 62, 8, w);
                FillRound(g, cx - 11, cy - 35, 22, 14, 5, w);
                using (Pen line = new Pen(accent, 4.5f)) { line.StartCap = LineCap.Round; line.EndCap = LineCap.Round; }
                using (Pen line = new Pen(accent, 4.5f))
                {
                    line.StartCap = LineCap.Round; line.EndCap = LineCap.Round;
                    for (int i = 0; i < 3; i++)
                    {
                        float yy = cy - 8 + i * 15;
                        g.DrawLine(line, cx - 11, yy, cx - 7, yy + 4);
                        g.DrawLine(line, cx - 7, yy + 4, cx + 1, yy - 4);
                        g.DrawLine(line, cx + 7, yy, cx + 14, yy);
                    }
                }
            }
            else if (kind == "sign")
            {
                FillRound(g, cx - 27, cy - 25, 54, 54, 9, w);
                FillRound(g, cx - 27, cy - 25, 54, 14, 7, Color.FromArgb(225, 255, 255, 255));
                using (Pen tab = new Pen(w, 7f)) { tab.StartCap = LineCap.Round; tab.EndCap = LineCap.Round; g.DrawLine(tab, cx - 14, cy - 33, cx - 14, cy - 22); g.DrawLine(tab, cx + 14, cy - 33, cx + 14, cy - 22); }
                using (Pen check = new Pen(accent, 6f)) { check.StartCap = LineCap.Round; check.EndCap = LineCap.Round; g.DrawLine(check, cx - 12, cy + 7, cx - 3, cy + 16); g.DrawLine(check, cx - 3, cy + 16, cx + 14, cy - 3); }
            }
        }
    }

    static void GenerateTabIcons(string dir)
    {
        TabIcon(dir, "nova-tab-home-on.png", "home", true);
        TabIcon(dir, "nova-tab-home-off.png", "home", false);
        TabIcon(dir, "nova-tab-category-on.png", "category", true);
        TabIcon(dir, "nova-tab-category-off.png", "category", false);
        TabIcon(dir, "nova-tab-cart-on.png", "cart", true);
        TabIcon(dir, "nova-tab-cart-off.png", "cart", false);
        TabIcon(dir, "nova-tab-mine-on.png", "mine", true);
        TabIcon(dir, "nova-tab-mine-off.png", "mine", false);
    }

    static void TabIcon(string dir, string file, string kind, bool on)
    {
        using (Bitmap bmp = Canvas(81, 81, Color.Transparent))
        {
            using (Graphics g = Prepare(bmp))
            {
                Color c = on ? Red : Color.FromArgb(154, 160, 170);
                using (Pen pen = new Pen(c, 5.5f))
                {
                    pen.StartCap = LineCap.Round; pen.EndCap = LineCap.Round; pen.LineJoin = LineJoin.Round;
                    if (kind == "home")
                    {
                        PointF[] roof = new PointF[] { new PointF(17, 39), new PointF(40.5f, 18), new PointF(64, 39) };
                        if (on) { using (SolidBrush b = new SolidBrush(c)) g.FillPolygon(b, roof); }
                        else g.DrawLines(pen, roof);
                        GraphicsPath body = RoundRect(23, 36, 35, 28, 6);
                        if (on) { using (SolidBrush b = new SolidBrush(c)) g.FillPath(b, body); }
                        else g.DrawPath(pen, body);
                        body.Dispose();
                        if (on) { FillRound(g, 36, 48, 9, 16, 4, Color.White); }
                        else g.DrawLine(pen, 40.5f, 48, 40.5f, 62);
                    }
                    else if (kind == "category")
                    {
                        float[,] pos = { { 19, 19 }, { 43, 19 }, { 19, 43 }, { 43, 43 } };
                        for (int i = 0; i < 4; i++)
                        {
                            GraphicsPath rp = RoundRect(pos[i, 0], pos[i, 1], 18, 18, 5);
                            if (on)
                            {
                                using (SolidBrush b = new SolidBrush(i == 1 ? Color.FromArgb(255, 148, 112) : c)) g.FillPath(b, rp);
                            }
                            else g.DrawPath(pen, rp);
                            rp.Dispose();
                        }
                    }
                    else if (kind == "cart")
                    {
                        using (SolidBrush b = new SolidBrush(c))
                        {
                            if (on)
                            {
                                FillRound(g, 20, 27, 41, 27, 7, c);
                                g.FillPolygon(b, new PointF[] { new PointF(27, 54), new PointF(54, 54), new PointF(47, 67), new PointF(27, 67) });
                                FillCircle(g, 27, 62, 5, c);
                                FillCircle(g, 54, 62, 5, c);
                            }
                        }
                        if (!on)
                        {
                            g.DrawLine(pen, 14, 20, 20, 20);
                            g.DrawLine(pen, 20, 20, 27, 52);
                            g.DrawLine(pen, 27, 52, 61, 52);
                            g.DrawLines(pen, new PointF[] { new PointF(24, 29), new PointF(64, 29), new PointF(59, 45), new PointF(27, 45) });
                            g.DrawEllipse(pen, 30, 57, 9, 9);
                            g.DrawEllipse(pen, 51, 57, 9, 9);
                        }
                        else
                        {
                            using (Pen cut = new Pen(Color.White, 4f)) { cut.StartCap = LineCap.Round; cut.EndCap = LineCap.Round; g.DrawLine(cut, 27, 34, 54, 34); }
                        }
                    }
                    else
                    {
                        GraphicsPath head = new GraphicsPath();
                        head.AddEllipse(27, 15, 27, 27);
                        if (on) { using (SolidBrush b = new SolidBrush(c)) g.FillPath(b, head); } else g.DrawPath(pen, head);
                        head.Dispose();
                        GraphicsPath body = new GraphicsPath();
                        body.AddArc(17, 43, 47, 44, 180, 180);
                        body.AddLine(64, 67, 64, 69);
                        body.AddLine(64, 69, 17, 69);
                        body.CloseFigure();
                        if (on) { using (SolidBrush b = new SolidBrush(c)) g.FillPath(b, body); } else g.DrawPath(pen, body);
                        body.Dispose();
                    }
                }
            }
            bmp.Save(Path.Combine(dir, file), ImageFormat.Png);
        }
    }

    static void GenerateMemberIcons(string dir)
    {
        MemberIcon(dir, "nova-member-account.png", Color.FromArgb(255, 122, 69), Color.FromArgb(240, 68, 46), "wallet");
        MemberIcon(dir, "nova-member-profile.png", Color.FromArgb(108, 140, 255), Color.FromArgb(139, 108, 255), "profile");
    }

    static void MemberIcon(string dir, string file, Color c1, Color c2, string kind)
    {
        using (Bitmap bmp = Canvas(88, 88, Color.Transparent))
        {
            using (Graphics g = Prepare(bmp))
            {
                FillCircle(g, 45, 47, 38, Color.FromArgb(20, 0, 0, 0));
                using (GraphicsPath p = new GraphicsPath())
                using (LinearGradientBrush b = Grad(6, 6, 76, 76, c1, c2, 135f))
                {
                    p.AddEllipse(6, 6, 76, 76);
                    g.FillPath(b, p);
                }
                if (kind == "wallet")
                {
                    FillRound(g, 22, 29, 44, 31, 8, Color.White);
                    FillRound(g, 43, 39, 21, 11, 4, Color.FromArgb(235, 240, 68, 46));
                    FillCircle(g, 53, 44.5f, 3, Color.White);
                }
                else
                {
                    FillCircle(g, 44, 34, 10, Color.White);
                    FillRound(g, 25, 48, 38, 18, 10, Color.White);
                    FillRound(g, 50, 52, 10, 5, 2.5f, Color.FromArgb(235, 108, 140, 255));
                }
            }
            bmp.Save(Path.Combine(dir, file), ImageFormat.Png);
        }
    }

    static void GenerateProducts(string dir)
    {
        ProductImage(dir, "nova-product-watch.png", "watch", Color.FromArgb(255, 236, 226), Color.FromArgb(255, 205, 180), Color.FromArgb(240, 68, 46));
        ProductImage(dir, "nova-product-headphones.png", "headphones", Color.FromArgb(230, 242, 255), Color.FromArgb(202, 224, 255), Color.FromArgb(76, 154, 255));
        ProductImage(dir, "nova-product-sneaker.png", "sneaker", Color.FromArgb(230, 249, 243), Color.FromArgb(198, 238, 228), Color.FromArgb(40, 184, 165));
        ProductImage(dir, "nova-product-bag.png", "bag", Color.FromArgb(255, 247, 224), Color.FromArgb(255, 231, 184), Color.FromArgb(255, 138, 61));
    }

    static void ProductTileBg(Graphics g, Color c1, Color c2, Color accent)
    {
        using (LinearGradientBrush b = Grad(0, 0, 800, 800, c1, c2, 135f)) g.FillRectangle(b, 0, 0, 800, 800);
        FillCircle(g, 650, 150, 190, Color.FromArgb(42, 255, 255, 255));
        FillCircle(g, 120, 680, 220, Color.FromArgb(30, 255, 255, 255));
        FillCircle(g, 700, 690, 120, A(accent, 26));
        FillEllipseRect(g, 175, 625, 450, 58, Color.FromArgb(32, 0, 0, 0));
    }

    static void ProductImage(string dir, string file, string kind, Color c1, Color c2, Color accent)
    {
        using (Bitmap bmp = Canvas(800, 800, Color.White))
        {
            using (Graphics g = Prepare(bmp))
            {
                ProductTileBg(g, c1, c2, accent);
                if (kind == "watch")
                {
                    FillRoundGrad(g, 325, 110, 150, 580, 58, Color.FromArgb(255, 255, 255), Color.FromArgb(238, 238, 242), 90f);
                    using (Pen stitch = new Pen(A(accent, 70), 6f)) { stitch.DashPattern = new float[] { 10, 10 }; g.DrawLine(stitch, 360, 142, 360, 656); g.DrawLine(stitch, 440, 142, 440, 656); }
                    FillRound(g, 285, 190, 45, 90, 20, Color.White);
                    FillRound(g, 470, 240, 30, 80, 12, Color.FromArgb(245, 245, 248));
                    FillRoundGrad(g, 272, 250, 256, 300, 58, Color.FromArgb(52, 58, 72), Color.FromArgb(28, 31, 40), 135f);
                    FillRoundGrad(g, 292, 270, 216, 260, 44, Color.FromArgb(84, 215, 226), Color.FromArgb(43, 156, 232), 135f);
                    using (Pen hand = new Pen(Color.White, 12f)) { hand.StartCap = LineCap.Round; hand.EndCap = LineCap.Round; g.DrawLine(hand, 400, 400, 400, 330); g.DrawLine(hand, 400, 400, 448, 426); }
                    FillCircle(g, 400, 400, 10, Color.White);
                    Star(g, 600, 290, 34, A(accent, 190));
                    Sparkle(g, 180, 260, 26, Color.White);
                }
                else if (kind == "headphones")
                {
                    using (Pen band = new Pen(Color.FromArgb(248, 250, 255), 58f)) { band.StartCap = LineCap.Round; band.EndCap = LineCap.Round; g.DrawArc(band, 190, 175, 420, 430, 190, 160); }
                    using (Pen band2 = new Pen(A(accent, 160), 16f)) { band2.StartCap = LineCap.Round; band2.EndCap = LineCap.Round; g.DrawArc(band2, 235, 225, 330, 330, 205, 130); }
                    FillRoundGrad(g, 170, 380, 150, 230, 62, Color.FromArgb(255, 255, 255), Color.FromArgb(220, 234, 255), 90f);
                    FillRoundGrad(g, 480, 380, 150, 230, 62, Color.FromArgb(255, 255, 255), Color.FromArgb(220, 234, 255), 90f);
                    FillRoundGrad(g, 198, 412, 94, 166, 42, Color.FromArgb(76, 154, 255), Color.FromArgb(64, 92, 220), 135f);
                    FillRoundGrad(g, 508, 412, 94, 166, 42, Color.FromArgb(76, 154, 255), Color.FromArgb(64, 92, 220), 135f);
                    FillCircle(g, 245, 495, 26, Color.FromArgb(190, 255, 255, 255));
                    FillCircle(g, 555, 495, 26, Color.FromArgb(190, 255, 255, 255));
                    Sparkle(g, 615, 255, 30, Color.White);
                    Star(g, 175, 300, 28, A(accent, 180));
                }
                else if (kind == "sneaker")
                {
                    // simple side-view sneaker
                    GraphicsPath upper = new GraphicsPath();
                    upper.AddBezier(155, 528, 152, 446, 206, 404, 286, 392);
                    upper.AddBezier(286, 392, 318, 336, 376, 302, 438, 310);
                    upper.AddBezier(438, 310, 478, 316, 502, 356, 520, 404);
                    upper.AddBezier(520, 404, 578, 420, 640, 462, 664, 528);
                    upper.CloseFigure();
                    using (LinearGradientBrush b = Grad(150, 300, 540, 240, Color.White, Color.FromArgb(236, 241, 244), 90f)) g.FillPath(b, upper);
                    upper.Dispose();
                    GraphicsPath heel = new GraphicsPath();
                    heel.AddBezier(155, 528, 152, 446, 206, 404, 286, 392);
                    heel.AddLine(286, 392, 260, 528);
                    heel.CloseFigure();
                    using (SolidBrush b = new SolidBrush(A(accent, 220))) g.FillPath(b, heel);
                    heel.Dispose();
                    GraphicsPath side = new GraphicsPath();
                    side.AddBezier(286, 505, 352, 452, 430, 452, 500, 512);
                    side.AddLine(488, 530, 280, 530);
                    side.CloseFigure();
                    using (SolidBrush b = new SolidBrush(A(accent, 195))) g.FillPath(b, side);
                    side.Dispose();
                    GraphicsPath toe = new GraphicsPath();
                    toe.AddBezier(560, 500, 596, 486, 640, 492, 662, 528);
                    toe.AddLine(662, 540, 548, 540);
                    toe.CloseFigure();
                    using (SolidBrush b = new SolidBrush(A(accent, 165))) g.FillPath(b, toe);
                    toe.Dispose();
                    GraphicsPath collar = new GraphicsPath();
                    collar.AddBezier(312, 392, 344, 348, 392, 328, 436, 336);
                    collar.AddBezier(436, 336, 456, 360, 440, 390, 410, 404);
                    collar.CloseFigure();
                    using (SolidBrush b = new SolidBrush(Color.FromArgb(46, 194, 179))) g.FillPath(b, collar);
                    collar.Dispose();
                    FillRoundGrad(g, 128, 512, 548, 102, 48, Color.White, Color.FromArgb(230, 236, 240), 90f);
                    FillRound(g, 142, 578, 520, 28, 14, A(accent, 225));
                    using (Pen lace = new Pen(Color.FromArgb(150, 162, 172), 9f)) { lace.StartCap = LineCap.Round; lace.EndCap = LineCap.Round; g.DrawLine(lace, 436, 384, 492, 372); g.DrawLine(lace, 448, 412, 512, 398); g.DrawLine(lace, 466, 440, 534, 426); }
                    FillRound(g, 200, 442, 42, 76, 16, Color.FromArgb(255, 255, 255));
                    Sparkle(g, 620, 250, 28, Color.White);
                    Star(g, 170, 260, 26, A(accent, 180));
                }
                else
                {
                    using (Pen handle = new Pen(Color.FromArgb(255, 138, 61), 26f)) { handle.StartCap = LineCap.Round; handle.EndCap = LineCap.Round; g.DrawArc(handle, 270, 150, 260, 290, 185, 170); }
                    FillRoundGrad(g, 210, 280, 380, 340, 64, Color.FromArgb(255, 255, 255), Color.FromArgb(255, 244, 232), 135f);
                    FillRoundGrad(g, 250, 330, 300, 200, 42, Color.FromArgb(255, 156, 86), Color.FromArgb(240, 88, 54), 135f);
                    using (Pen line = new Pen(Color.White, 12f)) { line.StartCap = LineCap.Round; line.EndCap = LineCap.Round; g.DrawLine(line, 320, 430, 480, 430); g.DrawLine(line, 320, 470, 430, 470); }
                    FillCircle(g, 415, 380, 22, Color.FromArgb(50, 255, 255, 255));
                    Star(g, 605, 265, 30, A(accent, 190));
                    Sparkle(g, 175, 280, 26, Color.White);
                }
            }
            bmp.Save(Path.Combine(dir, file), ImageFormat.Png);
        }
    }

    static void GenerateBanners(string dir)
    {
        Banner(dir, "nova-banner-1.png", "NOVA MALL · 新人专享", "夏日焕新季", "全场低至 5 折起", "立即抢购",
            Color.FromArgb(255, 240, 234), Color.FromArgb(255, 214, 198), Color.FromArgb(206, 45, 35), 1);
        Banner(dir, "nova-banner-2.png", "NOVA SELECT · 品质精选", "品质好物节", "精选尖货 满299减40", "马上逛逛",
            Color.FromArgb(230, 247, 245), Color.FromArgb(205, 235, 250), Color.FromArgb(20, 128, 118), 2);
        Banner(dir, "nova-banner-3.png", "NEW ARRIVAL · 新品首发", "新品首发", "潮流单品 尝鲜价", "抢先入手",
            Color.FromArgb(243, 236, 255), Color.FromArgb(255, 228, 217), Color.FromArgb(105, 72, 208), 3);
        Banner(dir, "nova-banner-4.png", "WEEKEND SALE · 周末特惠", "周末特惠", "领券下单 更划算", "立即领取",
            Color.FromArgb(255, 247, 219), Color.FromArgb(255, 224, 205), Color.FromArgb(205, 92, 35), 4);
    }

    static void Banner(string dir, string file, string tag, string title, string sub, string cta,
        Color bg1, Color bg2, Color inkColor, int variant)
    {
        using (Bitmap bmp = Canvas(1500, 690, bg1))
        {
            using (Graphics g = Prepare(bmp))
            {
                using (LinearGradientBrush b = Grad(0, 0, 1500, 690, bg1, bg2, 15f)) g.FillRectangle(b, 0, 0, 1500, 690);
                // background shapes
                FillCircle(g, 1320, 110, 250, Color.FromArgb(55, 255, 255, 255));
                FillCircle(g, 1020, 640, 220, Color.FromArgb(32, 255, 255, 255));
                using (Pen ring = new Pen(Color.FromArgb(50, 255, 255, 255), 18f)) g.DrawEllipse(ring, 1130, 330, 330, 330);
                // tag pill
                float tagW = 390;
                FillRound(g, 105, 105, tagW, 58, 29, Color.FromArgb(230, 255, 255, 255));
                DrawText(g, tag, 26, FontStyle.Bold, FontCN, inkColor, 105, 105, tagW, 58, StringAlignment.Center, StringAlignment.Center);
                // title
                DrawText(g, title, 108, FontStyle.Bold, FontCN, Ink, 100, 190, 860, 150, StringAlignment.Near, StringAlignment.Center);
                DrawText(g, sub, 46, FontStyle.Regular, FontCN, Color.FromArgb(230, 60, 56, 52), 105, 340, 800, 70, StringAlignment.Near, StringAlignment.Center);
                // cta button
                Color btnColor = variant == 2 ? Color.FromArgb(20, 138, 124) : (variant == 3 ? Color.FromArgb(105, 72, 208) : (variant == 4 ? Color.FromArgb(224, 97, 42) : Red));
                FillRound(g, 105, 448, 310, 88, 44, Color.FromArgb(38, 0, 0, 0));
                FillRoundGrad(g, 105, 442, 310, 88, 44, btnColor, variant == 1 ? Orange : btnColor, 90f);
                DrawText(g, cta + "  →", 34, FontStyle.Bold, FontCN, Color.White, 105, 442, 310, 88, StringAlignment.Center, StringAlignment.Center);
                // decorative sparkles
                Sparkle(g, 885, 165, 24, A(inkColor, 150));
                Sparkle(g, 856, 485, 18, Color.White);
                Star(g, 935, 310, 22, A(inkColor, 110));

                // right illustration card
                FillRound(g, 1020, 138, 390, 430, 46, Color.FromArgb(210, 255, 255, 255));
                if (variant == 1)
                {
                    // shopping bag + sun
                    FillCircle(g, 1358, 205, 68, Color.FromArgb(255, 200, 61));
                    using (Pen handle = new Pen(Red, 20f)) { handle.StartCap = LineCap.Round; handle.EndCap = LineCap.Round; g.DrawArc(handle, 1155, 210, 150, 170, 185, 170); }
                    FillRoundGrad(g, 1125, 260, 210, 230, 38, Red, Orange, 135f);
                    Star(g, 1230, 375, 42, Color.White);
                    FillRound(g, 1360, 420, 110, 95, 24, Color.FromArgb(255, 227, 214));
                    FillRound(g, 1382, 442, 66, 50, 12, Color.FromArgb(255, 183, 145));
                    Sparkle(g, 1080, 240, 22, Color.White);
                }
                else if (variant == 2)
                {
                    // headphones
                    using (Pen band = new Pen(Color.FromArgb(40, 184, 165), 34f)) { band.StartCap = LineCap.Round; band.EndCap = LineCap.Round; g.DrawArc(band, 1110, 195, 210, 210, 190, 160); }
                    FillRound(g, 1095, 300, 82, 135, 34, Color.White);
                    FillRound(g, 1255, 300, 82, 135, 34, Color.White);
                    FillRoundGrad(g, 1115, 322, 48, 92, 22, Color.FromArgb(76, 154, 255), Color.FromArgb(64, 92, 220), 135f);
                    FillRoundGrad(g, 1272, 322, 48, 92, 22, Color.FromArgb(76, 154, 255), Color.FromArgb(64, 92, 220), 135f);
                    FillCircle(g, 1350, 205, 56, Color.FromArgb(255, 200, 61));
                    Sparkle(g, 1090, 450, 22, Color.White);
                }
                else if (variant == 3)
                {
                    // watch + phone
                    FillRoundGrad(g, 1090, 210, 145, 290, 34, Color.FromArgb(86, 180, 255), Color.FromArgb(72, 96, 232), 135f);
                    FillRound(g, 1110, 240, 105, 230, 22, Color.FromArgb(34, 38, 54));
                    FillRound(g, 1122, 266, 81, 178, 16, Color.FromArgb(110, 220, 235));
                    Star(g, 1300, 330, 58, Color.FromArgb(176, 108, 255));
                    FillCircle(g, 1360, 205, 46, Color.FromArgb(255, 200, 61));
                    Sparkle(g, 1330, 470, 20, Color.White);
                }
                else
                {
                    // coupon + gift
                    FillRoundGrad(g, 1070, 220, 250, 150, 28, Red, Orange, 135f);
                    FillCircle(g, 1100, 295, 18, Color.FromArgb(235, 255, 238, 226));
                    FillCircle(g, 1290, 295, 18, Color.FromArgb(235, 255, 238, 226));
                    DrawText(g, "¥ 40", 56, FontStyle.Bold, FontEN, Color.White, 1110, 245, 180, 100, StringAlignment.Center, StringAlignment.Center);
                    FillRound(g, 1215, 380, 145, 145, 26, Color.FromArgb(255, 200, 61));
                    FillRound(g, 1200, 365, 175, 38, 14, Color.FromArgb(255, 224, 130));
                    FillRound(g, 1240, 380, 20, 145, 4, Color.FromArgb(240, 68, 46));
                    FillRound(g, 1315, 380, 20, 145, 4, Color.FromArgb(240, 68, 46));
                    Sparkle(g, 1095, 230, 20, Color.White);
                }
            }
            bmp.Save(Path.Combine(dir, file), ImageFormat.Png);
        }
    }

    static void MiniGlyph(Graphics g, string kind, float cx, float cy, float s, Color c)
    {
        using (Pen pen = new Pen(c, s * 0.09f))
        {
            pen.StartCap = LineCap.Round; pen.EndCap = LineCap.Round; pen.LineJoin = LineJoin.Round;
            if (kind == "bag")
            {
                g.DrawArc(pen, cx - s * 0.24f, cy - s * 0.46f, s * 0.48f, s * 0.48f, 180, 180);
                FillRound(g, cx - s * 0.4f, cy - s * 0.18f, s * 0.8f, s * 0.68f, s * 0.14f, c);
            }
            else if (kind == "watch")
            {
                FillRound(g, cx - s * 0.13f, cy - s * 0.5f, s * 0.26f, s, s * 0.1f, A(c, 150));
                FillRound(g, cx - s * 0.28f, cy - s * 0.28f, s * 0.56f, s * 0.56f, s * 0.16f, c);
                FillRound(g, cx - s * 0.19f, cy - s * 0.19f, s * 0.38f, s * 0.38f, s * 0.1f, Color.FromArgb(235, 255, 255, 255));
            }
            else if (kind == "headphones")
            {
                g.DrawArc(pen, cx - s * 0.36f, cy - s * 0.42f, s * 0.72f, s * 0.72f, 190, 160);
                FillRound(g, cx - s * 0.44f, cy - s * 0.08f, s * 0.25f, s * 0.46f, s * 0.12f, c);
                FillRound(g, cx + s * 0.19f, cy - s * 0.08f, s * 0.25f, s * 0.46f, s * 0.12f, c);
            }
            else if (kind == "shoe")
            {
                GraphicsPath p = new GraphicsPath();
                p.AddBezier(cx - s * 0.48f, cy + s * 0.16f, cx - s * 0.45f, cy - s * 0.04f, cx - s * 0.28f, cy - s * 0.16f, cx - s * 0.14f, cy - s * 0.14f);
                p.AddBezier(cx - s * 0.14f, cy - s * 0.14f, cx - s * 0.06f, cy - s * 0.36f, cx + s * 0.08f, cy - s * 0.42f, cx + s * 0.18f, cy - s * 0.3f);
                p.AddBezier(cx + s * 0.18f, cy - s * 0.3f, cx + s * 0.28f, cy - s * 0.14f, cx + s * 0.42f, cy - s * 0.02f, cx + s * 0.5f, cy + s * 0.16f);
                p.CloseFigure();
                using (SolidBrush b = new SolidBrush(c)) g.FillPath(b, p);
                p.Dispose();
                FillRound(g, cx - s * 0.5f, cy + s * 0.13f, s * 1.02f, s * 0.2f, s * 0.1f, c);
                using (Pen lace = new Pen(Color.White, s * 0.055f)) { lace.StartCap = LineCap.Round; lace.EndCap = LineCap.Round; g.DrawLine(lace, cx + s * 0.02f, cy - s * 0.14f, cx + s * 0.2f, cy - s * 0.12f); g.DrawLine(lace, cx + s * 0.06f, cy - s * 0.02f, cx + s * 0.26f, cy); }
            }
            else if (kind == "trophy")
            {
                FillRound(g, cx - s * 0.26f, cy - s * 0.45f, s * 0.52f, s * 0.46f, s * 0.16f, c);
                using (Pen cup = new Pen(c, s * 0.1f)) { cup.StartCap = LineCap.Round; cup.EndCap = LineCap.Round; g.DrawArc(cup, cx - s * 0.44f, cy - s * 0.36f, s * 0.34f, s * 0.3f, 90, 180); g.DrawArc(cup, cx + s * 0.1f, cy - s * 0.36f, s * 0.34f, s * 0.3f, -90, 180); }
                FillRound(g, cx - s * 0.06f, cy, s * 0.12f, s * 0.2f, s * 0.04f, c);
                FillRound(g, cx - s * 0.26f, cy + s * 0.18f, s * 0.52f, s * 0.12f, s * 0.05f, c);
                Star(g, cx, cy - s * 0.24f, s * 0.12f, Color.White);
            }
            else if (kind == "group")
            {
                FillCircle(g, cx - s * 0.18f, cy - s * 0.18f, s * 0.16f, c);
                FillRound(g, cx - s * 0.44f, cy, s * 0.52f, s * 0.32f, s * 0.14f, c);
                FillCircle(g, cx + s * 0.24f, cy - s * 0.06f, s * 0.13f, A(c, 200));
                FillRound(g, cx + s * 0.06f, cy + s * 0.08f, s * 0.4f, s * 0.24f, s * 0.11f, A(c, 200));
            }
            else if (kind == "shield")
            {
                GraphicsPath p = new GraphicsPath();
                p.AddPolygon(new PointF[] { new PointF(cx, cy - s * 0.46f), new PointF(cx + s * 0.4f, cy - s * 0.28f), new PointF(cx + s * 0.34f, cy + s * 0.15f), new PointF(cx, cy + s * 0.48f), new PointF(cx - s * 0.34f, cy + s * 0.15f), new PointF(cx - s * 0.4f, cy - s * 0.28f) });
                using (SolidBrush b = new SolidBrush(c)) g.FillPath(b, p);
                p.Dispose();
                using (Pen check = new Pen(Color.White, s * 0.1f)) { check.StartCap = LineCap.Round; check.EndCap = LineCap.Round; g.DrawLine(check, cx - s * 0.16f, cy, cx - s * 0.03f, cy + s * 0.14f); g.DrawLine(check, cx - s * 0.03f, cy + s * 0.14f, cx + s * 0.19f, cy - s * 0.12f); }
            }
            else
            {
                FillRound(g, cx - s * 0.42f, cy - s * 0.42f, s * 0.84f, s * 0.84f, s * 0.16f, A(c, 180));
                Star(g, cx, cy, s * 0.28f, c);
            }
        }
    }

    static void GenerateHotspot(string dir)
    {
        using (Bitmap bmp = Canvas(750, 640, Color.FromArgb(255, 250, 246)))
        {
            using (Graphics g = Prepare(bmp))
            {
                using (LinearGradientBrush b = Grad(0, 0, 750, 640, Color.FromArgb(255, 251, 247), Color.FromArgb(252, 245, 240), 90f)) g.FillRectangle(b, 0, 0, 750, 640);
                float margin = 18, gap = 16;
                float cw = (750 - margin * 2 - gap) / 2f;
                float ch = (640 - margin * 2 - gap) / 2f;
                HotspotCard(g, margin, margin, cw, ch, "热卖榜单", "人气好物精选", "trophy", Color.FromArgb(240, 68, 46), Color.FromArgb(255, 122, 69), "shoe", "watch");
                HotspotCard(g, margin + cw + gap, margin, cw, ch, "本周上新", "新鲜好物抢先看", "bag", Color.FromArgb(255, 177, 56), Color.FromArgb(255, 132, 54), "headphones", "bag");
                HotspotCard(g, margin, margin + ch + gap, cw, ch, "超值拼团", "拼着买更划算", "group", Color.FromArgb(40, 184, 165), Color.FromArgb(46, 156, 232), "bag", "watch");
                HotspotCard(g, margin + cw + gap, margin + ch + gap, cw, ch, "品牌精选", "品质好物保障", "shield", Color.FromArgb(139, 108, 255), Color.FromArgb(176, 108, 255), "watch", "headphones");
            }
            bmp.Save(Path.Combine(dir, "nova-hotspot.png"), ImageFormat.Png);
        }
    }

    static void HotspotCard(Graphics g, float x, float y, float w, float h, string title, string sub, string icon,
        Color c1, Color c2, string product1, string product2)
    {
        FillRound(g, x + 2, y + 6, w, h, 28, Color.FromArgb(20, 0, 0, 0));
        FillRoundGrad(g, x, y, w, h, 28, c1, c2, 135f);
        FillCircle(g, x + w - 34, y + 26, 82, Color.FromArgb(30, 255, 255, 255));
        FillCircle(g, x + w - 10, y + 4, 46, Color.FromArgb(28, 255, 255, 255));
        // icon badge
        FillCircle(g, x + 58, y + 58, 34, Color.FromArgb(64, 255, 255, 255));
        MiniGlyph(g, icon, x + 58, y + 58, 40, Color.White);
        DrawText(g, title, 46, FontStyle.Bold, FontCN, Color.White, x + 100, y + 24, w - 120, 62, StringAlignment.Near, StringAlignment.Center);
        FillRound(g, x + 24, y + 96, 214, 40, 20, Color.FromArgb(54, 255, 255, 255));
        DrawText(g, sub, 23, FontStyle.Regular, FontCN, Color.White, x + 24, y + 96, 214, 40, StringAlignment.Center, StringAlignment.Center);
        // product tiles
        float tile = 118, ty = y + h - tile - 18;
        FillRound(g, x + 22, ty, tile, tile, 22, Color.FromArgb(235, 255, 255, 255));
        FillRound(g, x + 22 + tile + 14, ty, tile, tile, 22, Color.FromArgb(235, 255, 255, 255));
        MiniGlyph(g, product1, x + 22 + tile / 2f, ty + tile / 2f, 78, A(c1, 230));
        MiniGlyph(g, product2, x + 22 + tile + 14 + tile / 2f, ty + tile / 2f, 78, A(c2, 240));
        Sparkle(g, x + w - 42, y + h - 42, 16, Color.FromArgb(120, 255, 255, 255));
    }

    static void GeneratePromoHeaders(string dir)
    {
        PromoHeader(dir, "nova-header-group.png", 1420, 184, Red, Orange, "拼团专场", "拼着买 更省心", "group");
        PromoHeader(dir, "nova-header-seckill.png", 1420, 184, Color.FromArgb(240, 68, 46), Color.FromArgb(255, 145, 62), "限时秒杀", "整点开抢 · 抢完即止", "flash");
        // Bargain background (gradient only; title is an overlay image)
        using (Bitmap bmp = Canvas(710, 96, Orange))
        {
            using (Graphics g = Prepare(bmp))
            {
                using (LinearGradientBrush b = Grad(0, 0, 710, 96, Color.FromArgb(240, 68, 46), Color.FromArgb(255, 145, 62), 15f)) g.FillRectangle(b, 0, 0, 710, 96);
                FillCircle(g, 610, 18, 90, Color.FromArgb(34, 255, 255, 255));
                FillCircle(g, 680, 85, 60, Color.FromArgb(26, 255, 255, 255));
                FillCircle(g, 50, 100, 74, Color.FromArgb(22, 255, 255, 255));
                Sparkle(g, 660, 48, 16, Color.FromArgb(120, 255, 255, 255));
            }
            bmp.Save(Path.Combine(dir, "nova-header-bargain.png"), ImageFormat.Png);
        }
        // transparent placeholders
        using (Bitmap bmp = Canvas(192, 61, Color.Transparent)) bmp.Save(Path.Combine(dir, "nova-title-blank.png"), ImageFormat.Png);
        // bargain title image
        using (Bitmap bmp = Canvas(280, 84, Color.Transparent))
        {
            using (Graphics g = Prepare(bmp))
            {
                DrawText(g, "疯狂砍价", 52, FontStyle.Bold, FontCN, Color.White, 0, 0, 280, 84, StringAlignment.Center, StringAlignment.Center);
            }
            bmp.Save(Path.Combine(dir, "nova-title-bargain.png"), ImageFormat.Png);
        }
    }

    static void PromoHeader(string dir, string file, int w, int h, Color c1, Color c2, string title, string tip, string icon)
    {
        using (Bitmap bmp = Canvas(w, h, c1))
        {
            using (Graphics g = Prepare(bmp))
            {
                using (LinearGradientBrush b = Grad(0, 0, w, h, c1, c2, 15f)) g.FillRectangle(b, 0, 0, w, h);
                FillCircle(g, w - 150, -20, 150, Color.FromArgb(34, 255, 255, 255));
                FillCircle(g, w - 300, h + 30, 130, Color.FromArgb(24, 255, 255, 255));
                FillCircle(g, 520, h / 2, 110, Color.FromArgb(18, 255, 255, 255));
                FillCircle(g, 92, 88, 34, Color.FromArgb(48, 255, 255, 255));
                MiniGlyph(g, icon, 92, 88, 42, Color.White);
                DrawText(g, title, 74, FontStyle.Bold, FontCN, Color.White, 140, 20, 420, h - 40, StringAlignment.Near, StringAlignment.Center);
                DrawText(g, tip, 38, FontStyle.Regular, FontCN, Color.FromArgb(235, 255, 255, 255), 540, 20, 520, h - 40, StringAlignment.Near, StringAlignment.Center);
                Sparkle(g, w - 90, 38, 16, Color.FromArgb(150, 255, 255, 255));
                Sparkle(g, w - 190, h - 36, 12, Color.FromArgb(120, 255, 255, 255));
            }
            bmp.Save(Path.Combine(dir, file), ImageFormat.Png);
        }
    }

    static void GeneratePageBackground(string dir)
    {
        using (Bitmap bmp = Canvas(750, 2000, Color.FromArgb(255, 249, 245)))
        {
            using (Graphics g = Prepare(bmp))
            {
                using (LinearGradientBrush b = Grad(0, 0, 750, 2000, Color.FromArgb(255, 247, 242), Color.FromArgb(243, 246, 249), 90f)) g.FillRectangle(b, 0, 0, 750, 2000);
                FillCircle(g, 690, 140, 280, Color.FromArgb(55, 255, 205, 185));
                FillCircle(g, 60, 520, 220, Color.FromArgb(38, 255, 224, 190));
                FillCircle(g, 700, 1040, 240, Color.FromArgb(40, 206, 232, 255));
                FillCircle(g, 40, 1480, 250, Color.FromArgb(34, 220, 206, 255));
                FillCircle(g, 690, 1910, 230, Color.FromArgb(36, 255, 211, 187));
                for (int i = 0; i < 18; i++)
                {
                    float x = (i * 173 + 40) % 750;
                    float y = (i * 291 + 120) % 2000;
                    FillCircle(g, x, y, 5 + (i % 3) * 2, Color.FromArgb(45, 255, 255, 255));
                }
            }
            bmp.Save(Path.Combine(dir, "nova-bg.png"), ImageFormat.Png);
        }
    }

    static void GenerateSplash(string dir)
    {
        using (Bitmap bmp = Canvas(750, 1334, Red))
        {
            using (Graphics g = Prepare(bmp))
            {
                using (LinearGradientBrush b = Grad(0, 0, 750, 1334, Color.FromArgb(240, 68, 46), Color.FromArgb(255, 178, 132), 105f)) g.FillRectangle(b, 0, 0, 750, 1334);
                FillCircle(g, 640, 180, 260, Color.FromArgb(44, 255, 255, 255));
                FillCircle(g, 90, 1090, 300, Color.FromArgb(38, 255, 255, 255));
                using (Pen ring = new Pen(Color.FromArgb(46, 255, 255, 255), 22f)) g.DrawEllipse(ring, 420, 830, 330, 330);
                // logo
                FillRound(g, 108, 148, 112, 112, 32, Color.White);
                using (Pen handle = new Pen(Red, 12f)) { handle.StartCap = LineCap.Round; handle.EndCap = LineCap.Round; g.DrawArc(handle, 140, 162, 48, 48, 180, 180); }
                Star(g, 164, 220, 22, Red);
                DrawText(g, "NOVA", 118, FontStyle.Bold, FontEN, Color.White, 245, 136, 400, 130, StringAlignment.Near, StringAlignment.Center);
                DrawText(g, "MALL", 42, FontStyle.Bold, FontEN, Color.FromArgb(235, 255, 255, 255), 250, 226, 300, 56, StringAlignment.Near, StringAlignment.Center);
                // center illustration
                using (Pen handle = new Pen(Color.White, 30f)) { handle.StartCap = LineCap.Round; handle.EndCap = LineCap.Round; g.DrawArc(handle, 235, 420, 280, 300, 185, 170); }
                FillRoundGrad(g, 180, 540, 390, 390, 86, Color.White, Color.FromArgb(255, 238, 228), 135f);
                FillRoundGrad(g, 240, 600, 270, 220, 52, Red, Orange, 135f);
                Star(g, 375, 710, 62, Color.White);
                FillCircle(g, 565, 490, 58, Color.FromArgb(255, 206, 76));
                Sparkle(g, 155, 480, 30, Color.White);
                Sparkle(g, 615, 705, 26, Color.White);
                Star(g, 610, 975, 30, Color.FromArgb(190, 255, 255, 255));
                DrawText(g, "精选好物 · 乐享生活", 44, FontStyle.Bold, FontCN, Color.White, 60, 1040, 630, 80, StringAlignment.Center, StringAlignment.Center);
                DrawText(g, "发现你的下一件心仪好物", 26, FontStyle.Regular, FontCN, Color.FromArgb(230, 255, 255, 255), 60, 1110, 630, 50, StringAlignment.Center, StringAlignment.Center);
            }
            bmp.Save(Path.Combine(dir, "nova-splash.png"), ImageFormat.Png);
        }
    }
}
'@

Add-Type -TypeDefinition $code -ReferencedAssemblies System.Drawing
[NovaThemeGenerator]::GenerateAll($outDir)
Write-Output "generated to $outDir"
