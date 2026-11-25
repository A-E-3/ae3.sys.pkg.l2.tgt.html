package ru.myx.ae3.l2.html;

import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Comment;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseArray;
import ru.myx.ae3.base.BaseObject;
import ru.myx.ae3.help.Format;
import ru.myx.ae3.i3.TargetInterface;
import ru.myx.ae3.l2.ContextHandler;
import ru.myx.ae3.l2.LayoutDefinition;
import ru.myx.ae3.l2.TargetContextAbstract;
import ru.myx.ae3.report.Report;

/** @author myx
 * @param <T> */
public abstract class HtmlDomTargetContext<T extends HtmlDomTargetContext<?>> extends TargetContextAbstract<T> {
	
	private final static Map<String, HtmlLayoutDefinition<?>> LAYOUTS;
	
	static {
		LAYOUTS = new TreeMap<>();
		HtmlDomTargetContext.LAYOUTS.put("container", HtmlLayoutContainer.INSTANCE);
		HtmlDomTargetContext.LAYOUTS.put("title", HtmlLayoutTitle.INSTANCE);
		HtmlDomTargetContext.LAYOUTS.put("grid", HtmlLayoutGrid.INSTANCE);
		HtmlDomTargetContext.LAYOUTS.put("image", HtmlLayoutImage.INSTANCE);
		HtmlDomTargetContext.LAYOUTS.put("link", HtmlLayoutLink.INSTANCE);
		/** IE doesn't support (ol/ul)+li -- li allows text children only. - replace by table, now
		 * fine with using sequence-attachment-west */
		// HtmlDomTargetContext.LAYOUTS.put( "numbered",
		// HtmlLayoutNumbered.INSTANCE );
		HtmlDomTargetContext.LAYOUTS.put("sequence", HtmlLayoutSequence.INSTANCE);
		HtmlDomTargetContext.LAYOUTS.put("sequence-attachment-west", HtmlLayoutSequenceAttachmentWest.INSTANCE);
		HtmlDomTargetContext.LAYOUTS.put("string", HtmlLayoutString.INSTANCE);
		
		HtmlDomTargetContext.LAYOUTS.put("html-tr", HtmlLayoutHtmlTr.INSTANCE);
		HtmlDomTargetContext.LAYOUTS.put("html-td", HtmlLayoutHtmlTd.INSTANCE);
	}

	private static final TransformerFactory transformerFactory;
	
	private static final Properties formatHtmlCompact;
	
	private static final Properties formatHtmlReadable;
	
	/** <= JAVA8 <code>
	private static final OutputFormat formatHtmlCompact;
		</code> */
	
	/** <= JAVA8 <code>
	private static final OutputFormat formatHtmlReadable;
		</code> */
	
	static {

		transformerFactory = TransformerFactory.newInstance();
		
		formatHtmlCompact = new Properties();
		HtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.INDENT, "no");
		HtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.ENCODING, StandardCharsets.UTF_8.name());
		HtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
		HtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.STANDALONE, "yes");
		HtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.METHOD, "html");
		HtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.VERSION, "4.0");
		HtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.MEDIA_TYPE, "text/html");
		HtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.DOCTYPE_PUBLIC, "-//W3C//DTD HTML 4.01 Transitional//EN");
		HtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.DOCTYPE_SYSTEM, "http://www.w3.org/TR/html4/loose.dtd");
		
		/** <= JAVA8 <code>
		formatHtmlCompact = new OutputFormat();
		HtmlDomTargetContext.formatHtmlCompact.setOmitXMLDeclaration(true);
		HtmlDomTargetContext.formatHtmlCompact.setOmitComments(true);
		HtmlDomTargetContext.formatHtmlCompact.setOmitDocumentType(false);
		HtmlDomTargetContext.formatHtmlCompact.setIndenting(false);
		HtmlDomTargetContext.formatHtmlCompact.setLineWidth(128);
		HtmlDomTargetContext.formatHtmlCompact.setEncoding(Engine.ENCODING_UTF8);
		HtmlDomTargetContext.formatHtmlCompact.setVersion("1.0");
		HtmlDomTargetContext.formatHtmlCompact.setStandalone(true);
		HtmlDomTargetContext.formatHtmlCompact.setMediaType("text/html");
		HtmlDomTargetContext.formatHtmlCompact.setDoctype("-//W3C//DTD HTML 4.01 Transitional//EN", "http://www.w3.org/TR/html4/loose.dtd");
		</code> */
		
		formatHtmlReadable = new Properties();
		HtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.INDENT, "yes");
		HtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.ENCODING, StandardCharsets.UTF_8.name());
		HtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
		HtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.STANDALONE, "yes");
		HtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.VERSION, "4.0");
		HtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.METHOD, "html");
		HtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.MEDIA_TYPE, "text/html");
		HtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.DOCTYPE_PUBLIC, "-//W3C//DTD HTML 4.01 Transitional//EN");
		HtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.DOCTYPE_SYSTEM, "http://www.w3.org/TR/html4/loose.dtd");
		
		/** <= JAVA8 <code>
		formatHtmlReadable = new OutputFormat();
		HtmlDomTargetContext.formatHtmlReadable.setOmitXMLDeclaration(false);
		HtmlDomTargetContext.formatHtmlReadable.setOmitComments(false);
		HtmlDomTargetContext.formatHtmlReadable.setOmitDocumentType(false);
		HtmlDomTargetContext.formatHtmlReadable.setIndenting(true);
		HtmlDomTargetContext.formatHtmlReadable.setLineWidth(80);
		HtmlDomTargetContext.formatHtmlReadable.setEncoding(Engine.ENCODING_UTF8);
		HtmlDomTargetContext.formatHtmlReadable.setVersion("1.0");
		HtmlDomTargetContext.formatHtmlReadable.setStandalone(true);
		HtmlDomTargetContext.formatHtmlReadable.setMediaType("text/html");
		HtmlDomTargetContext.formatHtmlReadable.setDoctype("-//W3C//DTD HTML 4.01 Transitional//EN", "http://www.w3.org/TR/html4/loose.dtd");
		</code> */
	}
	
	/**
	 *
	 */
	protected BaseObject object;
	
	/**
	 *
	 */
	protected final Document html;
	
	/**
	 *
	 */
	protected final Element htmlHead;
	
	/**
	 *
	 */
	protected final Element htmlBody;
	
	Element targetElement = null;
	
	private String title = null;
	
	/** @param iface */
	protected HtmlDomTargetContext(final TargetInterface iface) {
		
		super(iface);
		this.html = HtmlCommon.createHtmlDocument();
		
		// this.dump( ">>> doctype: " + this.html.getDoctype() + ", class=" +
		// this.html.getClass().getName() );
		
		/** doesn't go right after doctype %( */
		// document.insertBefore( document.createComment( "^^^ ie6 thing" ),
		// document.getDocumentElement );
		
		this.htmlHead = this.html.createElement("head");
		this.html.getDocumentElement().appendChild(this.htmlHead);
		{
			// <meta http-equiv="Content-Type" content="text/html;charset=utf-8"
			// />
			final Element meta = this.html.createElement("meta");
			meta.setAttribute("http-equiv", "Content-Type");
			meta.setAttribute("content", "text/html;charset=utf-8");
			this.htmlHead.appendChild(meta);
		}
		{
			// <link rel="stylesheet" type="text/css"
			// href="/!/skin/skin-standard-html/client/css/default.css">
			final Element meta = this.html.createElement("link");
			meta.setAttribute("rel", "stylesheet");
			meta.setAttribute("type", "text/css");
			meta.setAttribute("href", "/!/skin/skin-standard-html/client/css/default.css");
			this.htmlHead.appendChild(meta);
		}
		{
			// <link rel="stylesheet" type="text/css"
			// href="/!/skin/skin-standard-html/client/css/default.css">
			final Element meta = this.html.createElement("link");
			meta.setAttribute("rel", "stylesheet");
			meta.setAttribute("type", "text/css");
			meta.setAttribute("href", "/!/skin/skin-jsclient/css/web/default.css");
			this.htmlHead.appendChild(meta);
		}
		
		this.htmlBody = this.html.createElement("body");
		this.html.getDocumentElement().appendChild(this.htmlBody);
		
		this.targetElement = this.htmlBody;
	}
	
	@Override
	public void doFinish() {
		
		if (this.title != null && this.title.length() > 0) {
			final Element title = this.html.createElement("title");
			title.appendChild(this.html.createTextNode(this.title));
			this.htmlHead.appendChild(title);
		}
		HtmlCommon.doFinish(this.object, this.html, this.htmlHead, this.htmlBody, this);
		{
			final long dateCurrent = System.currentTimeMillis();
			final Comment comment = this.html.createComment(
					" Full HTML DOM tree generation took " + Format.Compact.toPeriod(dateCurrent - this.getDateStarted()) + " and consisted of " + this.getCountSteps()
							+ " step(s). ");
			this.html.appendChild(comment);
		}
	}
	
	@Override
	public boolean dump(final String s) {
		
		if (this.targetElement != null) {
			final Comment comment = this.html.createComment(
					" DEBUG: " + (s.length() > 150
						? s.substring(0, 100) + "..."
						: s) + " ");
			this.targetElement.appendChild(comment);
		}
		return super.dump(s);
	}
	
	@Override
	public void onLeave(final T target) {
		
		this.targetElement = (Element) this.targetElement.getParentNode();
	}
	
	@Override
	public BaseObject onNest(final T target, final BaseObject layout) {
		
		if (this.object == null) {
			this.object = layout;
		}
		assert layout != null : "NULL java value";
		if (this.title == null) {
			final BaseObject meta = Base.get(layout, "meta", null);
			if (meta != null) {
				final String title = Base.getString(meta, "title", "").trim();
				if (title.length() > 0) {
					this.dump("got title from 'meta': " + title);
					this.title = title;
				}
			}
		}
		if (this.title == null) {
			final String title = Base.getString(layout, "title", "").trim();
			if (title.length() > 0) {
				this.dump("got title: " + title);
				this.title = title;
			}
		}
		return super.onNest(target, layout);
	}
	
	/** to make visible locally */
	@Override
	protected BaseObject enterContent(final ContextHandler<T, BaseObject> handler, final BaseObject layout) {
		
		return super.enterContent(handler, layout);
	}
	
	/** to make visible locally */
	@Override
	protected BaseObject enterSequence(final ContextHandler<T, BaseObject> handler, final BaseArray array) {
		
		return super.enterSequence(handler, array);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	protected LayoutDefinition<T> getLayoutForContext(final String name) {
		
		return (LayoutDefinition<T>) HtmlDomTargetContext.LAYOUTS.get(name);
	}
	
	/** @param output
	 * @throws Exception */
	protected void store(final OutputStream output) throws Exception {
		
		try (final Writer writer = new OutputStreamWriter(output, StandardCharsets.UTF_8)) {
			final Transformer serializer = HtmlDomTargetContext.transformerFactory.newTransformer();
			serializer.setOutputProperties(HtmlDomTargetContext.formatHtmlReadable);
			serializer.transform(new DOMSource(this.html), new StreamResult(writer));
			/** <= JAVA8 <code>
			final XMLSerializer serial = new XMLSerializer(writer, HtmlDomTargetContext.formatHtmlReadable);
			serial.serialize(this.html);
			</code> */
		}
		output.close();
	}
	
	BaseObject setElement(final Node e) {
		
		this.dump("setElement: " + e);
		final String targetName = this.targetElement.getNodeName();
		if ("ol".equals(targetName)) {
			if (!"li".equals(e.getNodeName())) {
				final Element container = this.html.createElement("li");
				container.appendChild(e);
				this.targetElement.appendChild(container);
				return null;
			}
		} else //
		if ("tr".equals(targetName)) {
			if (!"td".equals(e.getNodeName())) {
				final Element container = this.html.createElement("td");
				container.appendChild(e);
				this.targetElement.appendChild(container);
				return null;
			}
		}
		this.targetElement.appendChild(e);
		return null;
	}
	
	BaseObject setString(final String s) {
		
		if (Report.MODE_DEBUG) {
			this.dump("setString: " + s);
		}
		final ContextHandler<T, BaseObject> contextHandler = this.getContextHandler();
		final Element string = this.html.createElement(
				contextHandler == HtmlLayoutNumbered.INSTANCE
					? "li"
					: contextHandler == HtmlLayoutHtmlTr.INSTANCE
						? "td"
						: "div");
		string.appendChild(
				s.length() == 0
					? this.html.createEntityReference("nbsp")
					: this.html.createTextNode(s));
		this.targetElement.appendChild(string);
		return null;
	}
}
