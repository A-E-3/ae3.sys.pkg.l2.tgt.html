package ru.myx.ae3.l2.html;

import java.io.File;
import java.net.URI;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.DOMImplementation;
import org.w3c.dom.Document;
import org.w3c.dom.DocumentType;
import org.w3c.dom.Element;
import org.w3c.dom.Node;

import ru.myx.ae3.Engine;
import ru.myx.ae3.base.BaseObject;
import ru.myx.ae3.binary.Transfer;
import ru.myx.ae3.binary.TransferCopier;

/**
 * 
 * @author myx
 * 
 */
public final class HtmlCommon {
	private static final DocumentBuilderFactory	factory;
	
	static {
		factory = DocumentBuilderFactory.newInstance();
		HtmlCommon.factory.setCoalescing( true );
		HtmlCommon.factory.setIgnoringComments( true );
		HtmlCommon.factory.setIgnoringElementContentWhitespace( false );
		HtmlCommon.factory.setNamespaceAware( true );
		HtmlCommon.factory.setValidating( false );
	}
	
	private final static TransferCopier			STYLE;
	
	private final static Node					STYLE_ELEMENT;
	
	static {
		/**
		 * FIXME: this is a problem - TPL is not exactly a source.
		 */
		STYLE = Transfer.createCopier( new File( Engine.PATH_PUBLIC,
				"resources/skin/skin-standard-html/client/css/default.css.tpl" ) );
		
		{
			final Document document = HtmlCommon.createHtmlDocument();
			
			if (HtmlCommon.STYLE.length() > 0) {
				final Element style = document.createElement( "style" );
				style.setAttribute( "type", "text/css" );
				style.appendChild( document.createTextNode( "//" ) );
				final String bootstrap = HtmlCommon.STYLE.toStringUtf8().trim();
				style.appendChild( document.createCDATASection( "\n" + bootstrap + "\n//" ) );
				STYLE_ELEMENT = style;
			} else {
				STYLE_ELEMENT = document.createDocumentFragment();
			}
		}
	}
	
	
	/**
	 * @return
	 */
	public static final Document createHtmlDocument() {
	
		try {
			/**
			 * Normal way doesn't insert doctype!
			 * 
			 * DOCTYPE:
			 * 
			 * http://www.opera.com/docs/specs/doctype/
			 * 
			 * https://developer.mozilla.org/en/Mozilla's_DOCTYPE_sniffing
			 * 
			 */
			final DOMImplementation implementation = HtmlCommon.factory.newDocumentBuilder().getDOMImplementation();
			
			final DocumentType docType = implementation.createDocumentType( "html", // "-//W3C//DTD XHTML 1.0 Transitional//EN",
					"-//W3C//DTD HTML 4.0 Transitional//EN", //
					// "http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd",
					"http://www.w3.org/TR/REC-html40/loose.dtd" );
			
			return implementation.createDocument( "http://www.w3.org/1999/xhtml", "html", docType );
			
		} catch (final ParserConfigurationException e) {
			throw new RuntimeException( e );
		}
	}
	
	
	/**
	 * 
	 * @param object
	 * @param html
	 * @param htmlHead
	 * @param htmlBody
	 * @param original
	 */
	static final void doFinish(
			final BaseObject object,
			final Document html,
			final Element htmlHead,
			final Element htmlBody,
			final HtmlDomTargetContext<?> original) {
	
		// <script type="text/javascript"
		// src="controls/js/require.js"></script>
		if (HtmlCommon.STYLE_ELEMENT == null) {
			final Element htmlHeadScript = html.createElement( "style" );
			htmlHeadScript.setAttribute( "type", "text/css" );
			final URI url = original.registerBinary( "$files/css/default.css", HtmlCommon.STYLE );
			htmlHeadScript.setAttribute( "src", url.toString() );
			htmlHead.appendChild( htmlHeadScript );
		} else {
			htmlHead.appendChild( html.importNode( HtmlCommon.STYLE_ELEMENT, true ) );
		}
	}
	
	
	private HtmlCommon() {
	
		//
	}
}
