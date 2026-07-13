package ru.myx.ae3.l2.xhtml;

import java.net.URI;

import org.w3c.dom.Element;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseObject;
import ru.myx.ae3.binary.TransferCopier;

class XhtmlLayoutImage extends XhtmlLayoutDefinition {
	
	public static final XhtmlLayoutImage	INSTANCE	= new XhtmlLayoutImage();
	
	private XhtmlLayoutImage() {
		//
	}
	
	@Override
	public BaseObject onExecute(final XhtmlDomTargetContext context, final BaseObject layout) {
		{
			final Object imageObject = Base.getJava( layout, "image", null );
			if (imageObject != null) {
				return null;
			}
		}
		{
			final Object binaryObject = Base.getJava( layout, "binary", null );
			if (binaryObject != null) {
				final URI uri = context.registerBinary( "$files/sample.jpg", (TransferCopier) binaryObject );
				if (uri == null) {
					return context.setString( "cannot get image URI" );
				}
				final Element link = context.html.createElement( "img" );
				link.setAttribute( "src", uri.toString() );
				return context.setElement( link );
			}
		}
		{
			final String hrefString = Base.getString( layout, "href", "" ).trim();
			if (hrefString.length() > 0) {
				assert false;
			}
		}
		context.dump( "unhandled image type - passing through" );
		return layout;
	}
}
