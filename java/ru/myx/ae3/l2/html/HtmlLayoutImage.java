package ru.myx.ae3.l2.html;

import java.net.URI;

import org.w3c.dom.Element;

import ru.myx.ae3.base.Base;
import ru.myx.ae3.base.BaseObject;
import ru.myx.ae3.binary.TransferCopier;

class HtmlLayoutImage<T extends HtmlDomTargetContext<T>> extends HtmlLayoutDefinition<T> {
	
	public static final HtmlLayoutImage<?>	INSTANCE	= new HtmlLayoutImage<>();
	
	
	private HtmlLayoutImage() {
	
		//
	}
	
	
	@Override
	public BaseObject onExecute(
			final T context,
			final BaseObject layout) {
	
		{
			final String hrefString = Base.getString( layout, "href", "" ).trim();
			if (hrefString.length() > 0) {
				final Element link = context.html.createElement( "img" );
				link.setAttribute( "src", hrefString.toString() );
				return context.setElement( link );
			}
		}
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
		context.dump( "unhandled image type - passing through" );
		return layout;
	}
}
