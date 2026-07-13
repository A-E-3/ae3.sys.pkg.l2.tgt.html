package ru.myx.ae3.l2.html;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.TreeMap;

import ru.myx.ae3.binary.Transfer;
import ru.myx.ae3.binary.TransferCopier;
import ru.myx.ae3.l2.folder.FolderTargetInterface;
import ru.myx.ae3.l2.skin.Skin;
import ru.myx.ae3.vfs.Storage;

/** @author myx */
public class HtmlFolderTargetContext extends HtmlDomTargetContext<HtmlFolderTargetContext> {

	/**
	 *
	 */
	protected final File folder;

	/**
	 *
	 */
	protected final File index;

	private final Map<String, URI> binaries = new TreeMap<>();
	
	/** @param skin
	 * @param folder
	 * @param index */
	public HtmlFolderTargetContext(final Skin skin, final File folder, final File index) {
		
		super(new FolderTargetInterface(Storage.getRoot(null)));
		this.doSetSkin(skin);
		this.folder = folder;
		this.index = index;
	}
	
	@Override
	public void doFinish() {
		
		super.doFinish();
		try {
			this.store(new FileOutputStream(this.index));
		} catch (final Exception e) {
			throw new RuntimeException(e);
		}
	}
	
	@Override
	public URI registerBinary(final String relativeName, final TransferCopier binary) {
		
		if (!this.binaries.containsKey(relativeName)) {
			try {
				/** error (if any) should happen before actual write */
				final URI uri = new URI(relativeName);
				/** write */
				final File file = new File(this.folder, relativeName).getAbsoluteFile();
				file.getParentFile().mkdirs();
				Transfer.toStream(binary.nextCopy(), new FileOutputStream(file), true);
				/** cache */
				this.binaries.put(relativeName, uri);
			} catch (final URISyntaxException e) {
				throw new RuntimeException(e);
			} catch (final FileNotFoundException e) {
				throw new RuntimeException(e);
			} catch (final IOException e) {
				throw new RuntimeException(e);
			}
		}
		return this.binaries.get(relativeName);
	}

}
