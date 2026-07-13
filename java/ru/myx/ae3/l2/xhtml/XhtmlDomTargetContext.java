package ru.myx.ae3.l2.xhtml;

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

/** @author myx */
public abstract class XhtmlDomTargetContext extends TargetContextAbstract<XhtmlDomTargetContext> {

	private final static Map<String, XhtmlLayoutDefinition> LAYOUTS;

	static {
		LAYOUTS = new TreeMap<>();
		XhtmlDomTargetContext.LAYOUTS.put("container", XhtmlLayoutContainer.INSTANCE);
		XhtmlDomTargetContext.LAYOUTS.put("title", XhtmlLayoutTitle.INSTANCE);
		XhtmlDomTargetContext.LAYOUTS.put("grid", XhtmlLayoutGrid.INSTANCE);
		XhtmlDomTargetContext.LAYOUTS.put("image", XhtmlLayoutImage.INSTANCE);
		XhtmlDomTargetContext.LAYOUTS.put("link", XhtmlLayoutLink.INSTANCE);
		/** IE doesn't support (ol/ul)+li -- li allows text children only. - replace by table, now
		 * fine with using sequence-attachment-west */
		// LAYOUTS.put( "numbered",
		// HtmlLayoutNumbered.INSTANCE );
		XhtmlDomTargetContext.LAYOUTS.put("sequence", XhtmlLayoutSequence.INSTANCE);
		XhtmlDomTargetContext.LAYOUTS.put("sequence-attachment-west", XhtmlLayoutSequenceAttachmentWest.INSTANCE);
		XhtmlDomTargetContext.LAYOUTS.put("string", XhtmlLayoutString.INSTANCE);

		XhtmlDomTargetContext.LAYOUTS.put("html-tr", XhtmlLayoutHtmlTr.INSTANCE);
		XhtmlDomTargetContext.LAYOUTS.put("html-td", XhtmlLayoutHtmlTd.INSTANCE);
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
		XhtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.INDENT, "no");
		XhtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.ENCODING, StandardCharsets.UTF_8.name());
		XhtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
		XhtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.STANDALONE, "yes");
		XhtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.VERSION, "1.0");
		XhtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.METHOD, "xml");
		XhtmlDomTargetContext.formatHtmlCompact.setProperty(OutputKeys.MEDIA_TYPE, "application/xhtml+xml");
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.DOCTYPE_PUBLIC, "-//W3C//DTD XHTML 1.0 Transitional//EN");
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.DOCTYPE_SYSTEM, "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd");
		
		/** <= JAVA8 <code>
		formatHtmlCompact = new OutputFormat();
		XhtmlDomTargetContext.formatHtmlCompact.setOmitXMLDeclaration(false);
		XhtmlDomTargetContext.formatHtmlCompact.setOmitComments(true);
		XhtmlDomTargetContext.formatHtmlCompact.setOmitDocumentType(false);
		XhtmlDomTargetContext.formatHtmlCompact.setIndenting(false);
		XhtmlDomTargetContext.formatHtmlCompact.setLineWidth(128);
		XhtmlDomTargetContext.formatHtmlCompact.setEncoding(Engine.ENCODING_UTF8);
		XhtmlDomTargetContext.formatHtmlCompact.setVersion("1.0");
		XhtmlDomTargetContext.formatHtmlCompact.setStandalone(true);
		XhtmlDomTargetContext.formatHtmlCompact.setMediaType("application/xhtml+xml");
		XhtmlDomTargetContext.formatHtmlCompact.setDoctype("-//W3C//DTD XHTML 1.0 Transitional//EN", "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd");
		</code> */
		
		formatHtmlReadable = new Properties();
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.INDENT, "yes");
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.ENCODING, StandardCharsets.UTF_8.name());
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.STANDALONE, "yes");
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.VERSION, "1.0");
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.METHOD, "xml");
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.MEDIA_TYPE, "application/xhtml+xml");
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.DOCTYPE_PUBLIC, "-//W3C//DTD XHTML 1.0 Transitional//EN");
		XhtmlDomTargetContext.formatHtmlReadable.setProperty(OutputKeys.DOCTYPE_SYSTEM, "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd");

		/** <= JAVA8 <code>
		formatHtmlReadable = new OutputFormat();
		XhtmlDomTargetContext.formatHtmlReadable.setOmitXMLDeclaration(false);
		XhtmlDomTargetContext.formatHtmlReadable.setOmitComments(false);
		XhtmlDomTargetContext.formatHtmlReadable.setOmitDocumentType(false);
		XhtmlDomTargetContext.formatHtmlReadable.setIndenting(true);
		XhtmlDomTargetContext.formatHtmlReadable.setLineWidth(80);
		XhtmlDomTargetContext.formatHtmlReadable.setEncoding(Engine.ENCODING_UTF8);
		XhtmlDomTargetContext.formatHtmlReadable.setVersion("1.0");
		XhtmlDomTargetContext.formatHtmlReadable.setStandalone(true);
		XhtmlDomTargetContext.formatHtmlReadable.setMediaType("application/xhtml+xml");
		XhtmlDomTargetContext.formatHtmlReadable.setDoctype("-//W3C//DTD XHTML 1.0 Transitional//EN", "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd");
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
	protected XhtmlDomTargetContext(final TargetInterface iface) {

		super(iface);
		this.html = XhtmlCommon.createXhtmlDocument();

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
		XhtmlCommon.doFinish(this.object, this.html, this.htmlHead, this.htmlBody, this);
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
	public void onLeave(final XhtmlDomTargetContext target) {

		this.targetElement = (Element) this.targetElement.getParentNode();
	}

	@Override
	public BaseObject onNest(final XhtmlDomTargetContext target, final BaseObject layout) {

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
	protected BaseObject enterContent(final ContextHandler<XhtmlDomTargetContext, BaseObject> handler, final BaseObject layout) {

		return super.enterContent(handler, layout);
	}

	/** to make visible locally */
	@Override
	protected BaseObject enterSequence(final ContextHandler<XhtmlDomTargetContext, BaseObject> handler, final BaseArray array) {

		return super.enterSequence(handler, array);
	}

	@Override
	protected LayoutDefinition<XhtmlDomTargetContext> getLayoutForContext(final String name) {

		return XhtmlDomTargetContext.LAYOUTS.get(name);
	}

	/** @param output
	 * @throws Exception */
	protected void store(final OutputStream output) throws Exception {

		try (final Writer writer = new OutputStreamWriter(output, StandardCharsets.UTF_8)) {
			final Transformer serializer = XhtmlDomTargetContext.transformerFactory.newTransformer();
			serializer.setOutputProperties(XhtmlDomTargetContext.formatHtmlReadable);
			serializer.transform(new DOMSource(this.html), new StreamResult(writer));
			/** <= JAVA8 <code>
			final XMLSerializer serial = new XMLSerializer(writer, XhtmlDomTargetContext.formatHtmlReadable);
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
		final ContextHandler<XhtmlDomTargetContext, BaseObject> contextHandler = this.getContextHandler();
		final Element string = this.html.createElement(
				contextHandler == XhtmlLayoutNumbered.INSTANCE
					? "li"
					: contextHandler == XhtmlLayoutHtmlTr.INSTANCE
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
